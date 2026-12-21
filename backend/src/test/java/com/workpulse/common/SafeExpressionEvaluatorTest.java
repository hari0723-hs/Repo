package com.workpulse.common;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class SafeExpressionEvaluatorTest {

    @Test
    void evaluatesArithmeticAndFunctionsSafely() {
        var vars = Map.of(
                "BASIC", new BigDecimal("26000"),
                "PAID_DAYS", new BigDecimal("24"),
                "DIVISOR", new BigDecimal("26"),
                "OT_HRS", new BigDecimal("2"),
                "OT_RATE", new BigDecimal("150")
        );
        BigDecimal base = SafeExpressionEvaluator.evaluate("ROUND(BASIC * PAID_DAYS / DIVISOR, 2)", vars);
        assertEquals(0, new BigDecimal("24000.00").compareTo(base));

        BigDecimal capped = SafeExpressionEvaluator.evaluate("MIN(BASIC, 15000)", vars);
        assertEquals(0, new BigDecimal("15000").compareTo(capped));

        BigDecimal cond = SafeExpressionEvaluator.evaluate("IF(OT_HRS > 0, OT_HRS * OT_RATE, 0)", vars);
        assertEquals(0, new BigDecimal("300").compareTo(cond));

        BigDecimal ceil = SafeExpressionEvaluator.evaluate("CEILING(12.1)", Map.of());
        assertEquals(0, new BigDecimal("13").compareTo(ceil));

        BigDecimal floor = SafeExpressionEvaluator.evaluate("FLOOR(12.9)", Map.of());
        assertEquals(0, new BigDecimal("12").compareTo(floor));
    }

    @Test
    void rejectsZeroDivisorAndCircularDependencies() {
        assertThrows(ApiException.class, () ->
                SafeExpressionEvaluator.evaluate("100 / 0", Map.of()));

        assertThrows(ApiException.class, () ->
                SafeExpressionEvaluator.topologicalSort(Map.of(
                        "A", "B + 10",
                        "B", "A + 20"
                )));
    }
}
