package com.workpulse.common;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.*;

/**
 * Safe recursive-descent formula evaluator for payroll and billing rules.
 * Supports BigDecimal arithmetic, variable references, comparisons,
 * IF(cond, trueVal, falseVal), MIN, MAX, ROUND, CEILING, FLOOR.
 * Zero eval, zero scripting engines, zero SQL execution.
 */
public final class SafeExpressionEvaluator {

    private static final MathContext MC = new MathContext(18, RoundingMode.HALF_UP);

    private SafeExpressionEvaluator() {}

    public static BigDecimal evaluate(String expression, Map<String, BigDecimal> variables) {
        if (expression == null || expression.isBlank()) {
            return BigDecimal.ZERO;
        }
        List<Token> tokens = tokenize(expression);
        Parser parser = new Parser(tokens, variables == null ? Map.of() : variables);
        BigDecimal result = parser.parseExpression();
        if (!parser.isAtEnd()) {
            throw new IllegalArgumentException("Unexpected token in formula: " + parser.peek().value);
        }
        return result;
    }

    public static Set<String> extractReferences(String expression) {
        if (expression == null || expression.isBlank()) return Set.of();
        Set<String> refs = new LinkedHashSet<>();
        Set<String> keywords = Set.of("IF", "MIN", "MAX", "ROUND", "CEILING", "FLOOR");
        for (Token t : tokenize(expression)) {
            if (t.type == TokenType.IDENT && !keywords.contains(t.value.toUpperCase())) {
                refs.add(t.value.toUpperCase());
            }
        }
        return refs;
    }

    public static List<String> topologicalSort(Map<String, String> formulas) {
        Map<String, Set<String>> deps = new LinkedHashMap<>();
        for (var e : formulas.entrySet()) {
            String key = e.getKey().toUpperCase();
            Set<String> refs = new LinkedHashSet<>();
            for (String r : extractReferences(e.getValue())) {
                if (formulas.containsKey(r) || formulas.containsKey(r.toLowerCase())) {
                    refs.add(r);
                }
            }
            deps.put(key, refs);
        }
        List<String> order = new ArrayList<>();
        Set<String> visiting = new HashSet<>();
        Set<String> visited = new HashSet<>();
        for (String node : deps.keySet()) {
            dfs(node, deps, visiting, visited, order);
        }
        return order;
    }

    private static void dfs(String node, Map<String, Set<String>> deps, Set<String> visiting, Set<String> visited, List<String> order) {
        if (visited.contains(node)) return;
        if (visiting.contains(node)) {
            throw ApiException.badRequest("CIRCULAR_DEPENDENCY", "Circular formula dependency detected involving: " + node);
        }
        visiting.add(node);
        for (String dep : deps.getOrDefault(node, Set.of())) {
            dfs(dep, deps, visiting, visited, order);
        }
        visiting.remove(node);
        visited.add(node);
        order.add(node);
    }

    private enum TokenType { NUMBER, IDENT, OP, LPAREN, RPAREN, COMMA }
    private record Token(TokenType type, String value) {}

    private static List<Token> tokenize(String expr) {
        List<Token> out = new ArrayList<>();
        int i = 0;
        int n = expr.length();
        while (i < n) {
            char c = expr.charAt(i);
            if (Character.isWhitespace(c)) {
                i++;
            } else if (Character.isDigit(c) || c == '.') {
                int start = i;
                while (i < n && (Character.isDigit(expr.charAt(i)) || expr.charAt(i) == '.')) i++;
                out.add(new Token(TokenType.NUMBER, expr.substring(start, i)));
            } else if (Character.isLetter(c) || c == '_') {
                int start = i;
                while (i < n && (Character.isLetterOrDigit(expr.charAt(i)) || expr.charAt(i) == '_')) i++;
                out.add(new Token(TokenType.IDENT, expr.substring(start, i)));
            } else if (c == '(') {
                out.add(new Token(TokenType.LPAREN, "(")); i++;
            } else if (c == ')') {
                out.add(new Token(TokenType.RPAREN, ")")); i++;
            } else if (c == ',') {
                out.add(new Token(TokenType.COMMA, ",")); i++;
            } else if ("+-*/<>!=".indexOf(c) >= 0) {
                if (i + 1 < n && expr.charAt(i + 1) == '=') {
                    out.add(new Token(TokenType.OP, expr.substring(i, i + 2)));
                    i += 2;
                } else {
                    out.add(new Token(TokenType.OP, String.valueOf(c)));
                    i++;
                }
            } else {
                throw new IllegalArgumentException("Unsupported character in formula: " + c);
            }
        }
        return out;
    }

    private static final class Parser {
        private final List<Token> tokens;
        private final Map<String, BigDecimal> vars;
        private int pos = 0;

        Parser(List<Token> tokens, Map<String, BigDecimal> vars) {
            this.tokens = tokens;
            this.vars = new HashMap<>();
            vars.forEach((k, v) -> this.vars.put(k.toUpperCase(), v == null ? BigDecimal.ZERO : v));
        }

        boolean isAtEnd() { return pos >= tokens.size(); }
        Token peek() { return tokens.get(pos); }
        Token next() { return tokens.get(pos++); }

        boolean matchOp(String op) {
            if (!isAtEnd() && peek().type == TokenType.OP && peek().value.equals(op)) {
                pos++;
                return true;
            }
            return false;
        }

        BigDecimal parseExpression() { return parseComparison(); }

        BigDecimal parseComparison() {
            BigDecimal left = parseAddSub();
            while (!isAtEnd() && peek().type == TokenType.OP) {
                String op = peek().value;
                if (Set.of("<", "<=", ">", ">=", "==", "=", "!=").contains(op)) {
                    next();
                    BigDecimal right = parseAddSub();
                    int cmp = left.compareTo(right);
                    boolean res = switch (op) {
                        case "<" -> cmp < 0;
                        case "<=" -> cmp <= 0;
                        case ">" -> cmp > 0;
                        case ">=" -> cmp >= 0;
                        case "==", "=" -> cmp == 0;
                        case "!=" -> cmp != 0;
                        default -> false;
                    };
                    left = res ? BigDecimal.ONE : BigDecimal.ZERO;
                } else {
                    break;
                }
            }
            return left;
        }

        BigDecimal parseAddSub() {
            BigDecimal left = parseMulDiv();
            while (!isAtEnd()) {
                if (matchOp("+")) left = left.add(parseMulDiv(), MC);
                else if (matchOp("-")) left = left.subtract(parseMulDiv(), MC);
                else break;
            }
            return left;
        }

        BigDecimal parseMulDiv() {
            BigDecimal left = parseUnary();
            while (!isAtEnd()) {
                if (matchOp("*")) left = left.multiply(parseUnary(), MC);
                else if (matchOp("/")) {
                    BigDecimal denom = parseUnary();
                    if (denom.compareTo(BigDecimal.ZERO) == 0) {
                        throw ApiException.badRequest("ZERO_DIVISOR", "Division by zero in formula");
                    }
                    left = left.divide(denom, MC);
                } else break;
            }
            return left;
        }

        BigDecimal parseUnary() {
            if (matchOp("-")) return parseUnary().negate();
            if (matchOp("+")) return parseUnary();
            return parsePrimary();
        }

        BigDecimal parsePrimary() {
            if (isAtEnd()) throw new IllegalArgumentException("Unexpected end of formula");
            Token t = next();
            if (t.type == TokenType.NUMBER) {
                return new BigDecimal(t.value);
            }
            if (t.type == TokenType.LPAREN) {
                BigDecimal val = parseExpression();
                if (isAtEnd() || next().type != TokenType.RPAREN) {
                    throw new IllegalArgumentException("Missing closing parenthesis in formula");
                }
                return val;
            }
            if (t.type == TokenType.IDENT) {
                String name = t.value.toUpperCase();
                if (!isAtEnd() && peek().type == TokenType.LPAREN) {
                    next(); // consume '('
                    List<BigDecimal> args = new ArrayList<>();
                    if (isAtEnd() || peek().type != TokenType.RPAREN) {
                        do {
                            args.add(parseExpression());
                        } while (!isAtEnd() && peek().type == TokenType.COMMA && next() != null);
                    }
                    if (isAtEnd() || next().type != TokenType.RPAREN) {
                        throw new IllegalArgumentException("Missing closing parenthesis for function: " + name);
                    }
                    return evalFunction(name, args);
                }
                return vars.getOrDefault(name, BigDecimal.ZERO);
            }
            throw new IllegalArgumentException("Unexpected token: " + t.value);
        }

        BigDecimal evalFunction(String fn, List<BigDecimal> args) {
            return switch (fn) {
                case "IF" -> {
                    if (args.size() != 3) throw new IllegalArgumentException("IF requires 3 arguments");
                    yield args.get(0).compareTo(BigDecimal.ZERO) != 0 ? args.get(1) : args.get(2);
                }
                case "MIN" -> {
                    if (args.isEmpty()) throw new IllegalArgumentException("MIN requires at least 1 argument");
                    yield args.stream().min(BigDecimal::compareTo).orElse(BigDecimal.ZERO);
                }
                case "MAX" -> {
                    if (args.isEmpty()) throw new IllegalArgumentException("MAX requires at least 1 argument");
                    yield args.stream().max(BigDecimal::compareTo).orElse(BigDecimal.ZERO);
                }
                case "ROUND" -> {
                    if (args.isEmpty() || args.size() > 2) throw new IllegalArgumentException("ROUND requires 1 or 2 arguments");
                    int scale = args.size() == 2 ? args.get(1).intValue() : 0;
                    yield args.get(0).setScale(scale, RoundingMode.HALF_UP);
                }
                case "CEILING" -> {
                    if (args.size() != 1) throw new IllegalArgumentException("CEILING requires 1 argument");
                    yield args.get(0).setScale(0, RoundingMode.CEILING);
                }
                case "FLOOR" -> {
                    if (args.size() != 1) throw new IllegalArgumentException("FLOOR requires 1 argument");
                    yield args.get(0).setScale(0, RoundingMode.FLOOR);
                }
                default -> throw new IllegalArgumentException("Unsupported function: " + fn);
            };
        }
    }
}
