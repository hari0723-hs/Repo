"use client";

import React, { useEffect, useState, useCallback } from "react";
import {
  LayoutDashboard, Building2, UserPlus, Users, FileSignature, CalendarCheck,
  Receipt, Wallet, ShieldCheck, FileBarChart, FileText, Package, Sparkles,
  Plug, Settings, ShieldAlert, Search, Sun, Moon, Bell, CheckSquare,
  Menu, X, LogOut, RefreshCw, Plus, AlertTriangle, CheckCircle2, Clock,
  Lock, Send, DollarSign, ChevronRight, Globe, Layers
} from "lucide-react";
import { apiFetch, fmtCurrency, getToken, setToken } from "@/lib/api";
import { Lang, TRANSLATIONS } from "@/lib/i18n";

type ModuleKey =
  | "dashboard" | "customer" | "onboarding" | "employees" | "contracts"
  | "attendance" | "invoices" | "payroll" | "compliance" | "reports"
  | "documents" | "procurement" | "extras" | "integrations" | "agency" | "audit";

export default function WorkPulseApp() {
  const [token, setTok] = useState<string | null>(null);
  const [lang, setLang] = useState<Lang>("en");
  const [dark, setDark] = useState(false);
  const [compact, setCompact] = useState(true);
  const [sidebarOpen, setSidebarOpen] = useState(true);
  const [active, setActive] = useState<ModuleKey>("dashboard");
  const [year, setYear] = useState(2026);
  const [month, setMonth] = useState(12);
  const [fy, setFy] = useState("2026-27");
  const [search, setSearch] = useState("");
  const [statusMsg, setStatusMsg] = useState<{ type: "ok" | "err"; text: string } | null>(null);
  const [loading, setLoading] = useState(false);

  // Auth state
  const [authMode, setAuthMode] = useState<"login" | "register">("login");
  const [companyCode, setCompanyCode] = useState("");
  const [companyName, setCompanyName] = useState("");
  const [adminName, setAdminName] = useState("");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [me, setMe] = useState<{ user?: { fullName: string; roleCode: string; email: string }; tenant?: { name: string; code: string } } | null>(null);

  // Domain Data
  const [dashboard, setDashboard] = useState<Record<string, Record<string, string | number>> | null>(null);
  const [clients, setClients] = useState<Array<Record<string, unknown>>>([]);
  const [employees, setEmployees] = useState<Array<Record<string, unknown>>>([]);
  const [contracts, setContracts] = useState<Array<Record<string, unknown>>>([]);
  const [attendance, setAttendance] = useState<Array<Record<string, unknown>>>([]);
  const [runs, setRuns] = useState<Array<Record<string, unknown>>>([]);
  const [selectedRunSheets, setSelectedRunSheets] = useState<Array<Record<string, unknown>>>([]);
  const [invoices, setInvoices] = useState<Array<Record<string, unknown>>>([]);
  const [reports, setReports] = useState<Array<Record<string, unknown>>>([]);
  const [rules, setRules] = useState<Array<Record<string, unknown>>>([]);
  const [stateForms, setStateForms] = useState<Array<Record<string, unknown>>>([]);
  const [integrations, setIntegrations] = useState<Array<Record<string, unknown>>>([]);
  const [auditLogs, setAuditLogs] = useState<Array<Record<string, unknown>>>([]);
  const [vendors, setVendors] = useState<Array<Record<string, unknown>>>([]);
  const [inventory, setInventory] = useState<Array<Record<string, unknown>>>([]);
  const [extras, setExtras] = useState<Array<Record<string, unknown>>>([]);
  const [candidates, setCandidates] = useState<Array<Record<string, unknown>>>([]);

  // Quick AI & Formula state
  const [aiPrompt, setAiPrompt] = useState("Show missing UAN count and margin summary");
  const [aiReply, setAiReply] = useState<string>("");
  const [formulaExpr, setFormulaExpr] = useState("ROUND(BASIC * PAID_DAYS / DIVISOR, 2)");
  const [formulaResult, setFormulaResult] = useState<string>("");

  // Quick Create Employee Form
  const [showNewEmp, setShowNewEmp] = useState(false);
  const [empForm, setEmpForm] = useState({ employeeCode: "", firstName: "", lastName: "", designation: "", monthlyGross: "26000", monthlyBillingRate: "39000", otPayRate: "150", otBillRate: "200", salaryDivisor: "26" });

  const t = TRANSLATIONS[lang];

  useEffect(() => {
    const saved = getToken();
    if (saved) setTok(saved);
  }, []);

  useEffect(() => {
    document.documentElement.classList.toggle("dark", dark);
  }, [dark]);

  const notify = (type: "ok" | "err", text: string) => {
    setStatusMsg({ type, text });
    setTimeout(() => setStatusMsg(null), 5000);
  };

  const loadWorkspace = useCallback(async () => {
    if (!token) return;
    setLoading(true);
    try {
      const [meData, dashData] = await Promise.all([
        apiFetch<typeof me>("/auth/me"),
        apiFetch<typeof dashboard>("/dashboard"),
      ]);
      setMe(meData);
      setDashboard(dashData);
      const [cl, em, ct, at, rn, inv, rep, rl, sf, intg, aud, vn, iv, ex, cand] = await Promise.all([
        apiFetch<Array<Record<string, unknown>>>("/customer/clients"),
        apiFetch<Array<Record<string, unknown>>>("/employees"),
        apiFetch<Array<Record<string, unknown>>>("/contracts"),
        apiFetch<Array<Record<string, unknown>>>(`/attendance?year=${year}&month=${month}`),
        apiFetch<Array<Record<string, unknown>>>("/payroll/runs"),
        apiFetch<Array<Record<string, unknown>>>("/invoices"),
        apiFetch<Array<Record<string, unknown>>>("/reports/catalog"),
        apiFetch<Array<Record<string, unknown>>>("/compliance/rules"),
        apiFetch<Array<Record<string, unknown>>>("/compliance/state-forms"),
        apiFetch<Array<Record<string, unknown>>>("/integrations"),
        apiFetch<Array<Record<string, unknown>>>("/audit-logs"),
        apiFetch<Array<Record<string, unknown>>>("/vendors"),
        apiFetch<Array<Record<string, unknown>>>("/inventory"),
        apiFetch<Array<Record<string, unknown>>>("/extras"),
        apiFetch<Array<Record<string, unknown>>>("/onboarding/candidates"),
      ]);
      setClients(cl); setEmployees(em); setContracts(ct); setAttendance(at);
      setRuns(rn); setInvoices(inv); setReports(rep); setRules(rl);
      setStateForms(sf); setIntegrations(intg); setAuditLogs(aud);
      setVendors(vn); setInventory(iv); setExtras(ex); setCandidates(cand);
      if (rn.length > 0 && rn[0].id) {
        const det = await apiFetch<{ paysheets: Array<Record<string, unknown>> }>(`/payroll/runs/${rn[0].id}`);
        setSelectedRunSheets(det.paysheets || []);
      }
    } catch (e) {
      notify("err", e instanceof Error ? e.message : "Failed to connect to backend API");
    } finally {
      setLoading(false);
    }
  }, [token, year, month]);

  useEffect(() => {
    loadWorkspace();
  }, [loadWorkspace]);

  const handleAuth = async (e: React.FormEvent) => {
    e.preventDefault();
    setLoading(true);
    try {
      const endpoint = authMode === "register" ? "/auth/register-tenant" : "/auth/login";
      const payload = authMode === "register"
        ? { companyCode, companyName, adminName, adminEmail: email, password }
        : { companyCode, username: email, password };
      const res = await apiFetch<{ accessToken: string }>(endpoint, { method: "POST", body: JSON.stringify(payload) });
      setToken(res.accessToken);
      setTok(res.accessToken);
      notify("ok", authMode === "register" ? "Workspace created and signed in" : "Signed in successfully");
    } catch (err) {
      notify("err", err instanceof Error ? err.message : "Authentication failed");
    } finally {
      setLoading(false);
    }
  };

  const handleLogout = () => {
    setToken(null);
    setTok(null);
    setMe(null);
  };

  const handleCreateEmployee = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      await apiFetch("/employees", {
        method: "POST",
        body: JSON.stringify({
          ...empForm,
          monthlyGross: Number(empForm.monthlyGross),
          monthlyBasic: Number(empForm.monthlyGross),
          monthlyBillingRate: Number(empForm.monthlyBillingRate),
          otPayRate: Number(empForm.otPayRate),
          otBillRate: Number(empForm.otBillRate),
          salaryDivisor: Number(empForm.salaryDivisor),
        }),
      });
      setShowNewEmp(false);
      notify("ok", "Employee created successfully");
      loadWorkspace();
    } catch (err) {
      notify("err", err instanceof Error ? err.message : "Could not create employee");
    }
  };

  const handleCalculatePayroll = async () => {
    try {
      await apiFetch("/payroll/calculate", {
        method: "POST",
        body: JSON.stringify({ year, month, runType: "REGULAR" }),
      });
      notify("ok", `Payroll calculated for ${year}-${String(month).padStart(2, "0")}`);
      loadWorkspace();
    } catch (err) {
      notify("err", err instanceof Error ? err.message : "Calculation failed");
    }
  };

  const handleRunAction = async (runId: string, action: "approve" | "lock" | "publish" | "payment-batch") => {
    try {
      await apiFetch(`/payroll/${runId}/${action}`, { method: "POST" });
      notify("ok", `Run action '${action}' completed`);
      loadWorkspace();
    } catch (err) {
      notify("err", err instanceof Error ? err.message : `Action ${action} failed`);
    }
  };

  const handleFormulaTest = async () => {
    try {
      const res = await apiFetch<{ result: string }>("/payroll/formula/preview", {
        method: "POST",
        body: JSON.stringify({
          expression: formulaExpr,
          variables: { BASIC: 26000, PAID_DAYS: 24, DIVISOR: 26, OT_HRS: 2, OT_RATE: 150 },
        }),
      });
      setFormulaResult(res.result);
    } catch (err) {
      notify("err", err instanceof Error ? err.message : "Formula error");
    }
  };

  const handleAiQuery = async () => {
    try {
      const res = await apiFetch<{ answer: string }>("/ai/query", {
        method: "POST",
        body: JSON.stringify({ prompt: aiPrompt }),
      });
      setAiReply(res.answer);
    } catch (err) {
      notify("err", err instanceof Error ? err.message : "AI query failed");
    }
  };

  if (!token) {
    return (
      <div className="min-h-screen flex items-center justify-center bg-[#0f1f3d] p-4">
        <div className="w-full max-w-md bg-white dark:bg-slate-900 rounded-xl shadow-2xl border border-slate-200 dark:border-slate-700 p-7">
          <div className="flex items-center gap-3 mb-6">
            <div className="w-10 h-10 rounded-lg bg-blue-600 flex items-center justify-center text-white font-bold text-lg">W</div>
            <div>
              <h1 className="text-xl font-bold text-slate-900 dark:text-white tracking-tight">WorkPulse</h1>
              <p className="text-xs text-slate-500">HRMS • Payroll • Manpower • Compliance • Billing</p>
            </div>
          </div>

          <div className="flex rounded-lg bg-slate-100 dark:bg-slate-800 p-1 mb-5 text-xs font-medium">
            <button onClick={() => setAuthMode("login")} className={`flex-1 py-1.5 rounded-md ${authMode === "login" ? "bg-white dark:bg-slate-700 shadow text-blue-600" : "text-slate-600 dark:text-slate-300"}`}>
              Sign In
            </button>
            <button onClick={() => setAuthMode("register")} className={`flex-1 py-1.5 rounded-md ${authMode === "register" ? "bg-white dark:bg-slate-700 shadow text-blue-600" : "text-slate-600 dark:text-slate-300"}`}>
              New Tenant
            </button>
          </div>

          {statusMsg && (
            <div className={`mb-4 p-3 rounded-lg text-xs flex items-center gap-2 ${statusMsg.type === "err" ? "bg-red-50 text-red-700 border border-red-200" : "bg-emerald-50 text-emerald-700 border border-emerald-200"}`}>
              {statusMsg.type === "err" ? <AlertTriangle className="w-4 h-4" /> : <CheckCircle2 className="w-4 h-4" />}
              <span>{statusMsg.text}</span>
            </div>
          )}

          <form onSubmit={handleAuth} className="space-y-3 text-sm">
            <div>
              <label className="block text-xs font-medium text-slate-600 dark:text-slate-300 mb-1">Company Code *</label>
              <input required value={companyCode} onChange={(e) => setCompanyCode(e.target.value)} placeholder="e.g. ACME01"
                className="w-full px-3 py-2 border border-slate-300 dark:border-slate-700 rounded-lg bg-transparent focus:ring-2 focus:ring-blue-500 outline-none" />
            </div>
            {authMode === "register" && (
              <>
                <div>
                  <label className="block text-xs font-medium text-slate-600 dark:text-slate-300 mb-1">Organization Legal Name *</label>
                  <input required value={companyName} onChange={(e) => setCompanyName(e.target.value)} placeholder="Acme Staffing Pvt Ltd"
                    className="w-full px-3 py-2 border border-slate-300 dark:border-slate-700 rounded-lg bg-transparent focus:ring-2 focus:ring-blue-500 outline-none" />
                </div>
                <div>
                  <label className="block text-xs font-medium text-slate-600 dark:text-slate-300 mb-1">Owner Full Name *</label>
                  <input required value={adminName} onChange={(e) => setAdminName(e.target.value)} placeholder="Full Name"
                    className="w-full px-3 py-2 border border-slate-300 dark:border-slate-700 rounded-lg bg-transparent focus:ring-2 focus:ring-blue-500 outline-none" />
                </div>
              </>
            )}
            <div>
              <label className="block text-xs font-medium text-slate-600 dark:text-slate-300 mb-1">Email / Username *</label>
              <input required type="email" value={email} onChange={(e) => setEmail(e.target.value)} placeholder="admin@company.com"
                className="w-full px-3 py-2 border border-slate-300 dark:border-slate-700 rounded-lg bg-transparent focus:ring-2 focus:ring-blue-500 outline-none" />
            </div>
            <div>
              <label className="block text-xs font-medium text-slate-600 dark:text-slate-300 mb-1">Password *</label>
              <input required type="password" value={password} onChange={(e) => setPassword(e.target.value)} placeholder="Minimum 8 characters"
                className="w-full px-3 py-2 border border-slate-300 dark:border-slate-700 rounded-lg bg-transparent focus:ring-2 focus:ring-blue-500 outline-none" />
            </div>
            <button disabled={loading} type="submit"
              className="w-full py-2.5 mt-2 bg-blue-600 hover:bg-blue-700 text-white font-semibold rounded-lg transition disabled:opacity-50">
              {loading ? "Processing..." : authMode === "register" ? "Create Tenant & Enter" : "Sign In"}
            </button>
          </form>
          <p className="mt-4 text-[11px] text-center text-slate-400">
            No shared default passwords. Tenant-scoped RBAC &amp; tamper-evident audit enabled.
          </p>
        </div>
      </div>
    );
  }

  const navItems: Array<{ key: ModuleKey; label: string; icon: React.ComponentType<{ className?: string }>; group?: string }> = [
    { key: "dashboard", label: t.dashboard, icon: LayoutDashboard, group: "PRIMARY" },
    { key: "customer", label: t.customer, icon: Building2, group: "PRIMARY" },
    { key: "onboarding", label: t.onboarding, icon: UserPlus, group: "PRIMARY" },
    { key: "employees", label: t.employees, icon: Users, group: "PRIMARY" },
    { key: "contracts", label: t.contracts, icon: FileSignature, group: "PRIMARY" },
    { key: "attendance", label: t.attendance, icon: CalendarCheck, group: "PRIMARY" },
    { key: "invoices", label: t.invoices, icon: Receipt, group: "PRIMARY" },
    { key: "payroll", label: t.payroll, icon: Wallet, group: "PRIMARY" },
    { key: "compliance", label: t.compliance, icon: ShieldCheck, group: "OPERATIONS" },
    { key: "reports", label: t.reports, icon: FileBarChart, group: "OPERATIONS" },
    { key: "documents", label: t.documents, icon: FileText, group: "OPERATIONS" },
    { key: "procurement", label: t.procurement, icon: Package, group: "GEAR" },
    { key: "extras", label: t.extras, icon: Sparkles, group: "GEAR" },
    { key: "integrations", label: t.integrations, icon: Plug, group: "SYSTEM" },
    { key: "agency", label: t.agency, icon: Settings, group: "SYSTEM" },
    { key: "audit", label: t.audit, icon: ShieldAlert, group: "SYSTEM" },
  ];

  const pad = compact ? "px-3 py-1.5" : "px-4 py-2.5";

  return (
    <div className="min-h-screen flex bg-[var(--wp-bg)] text-[var(--wp-text)]">
      {/* Navy Sidebar */}
      <aside className={`${sidebarOpen ? "w-56" : "w-14"} transition-all duration-200 bg-[#0f1f3d] text-slate-200 flex flex-col shrink-0 border-r border-slate-800`}>
        <div className="h-12 flex items-center justify-between px-3 border-b border-slate-800">
          {sidebarOpen && (
            <div className="flex items-center gap-2 min-w-0">
              <div className="w-7 h-7 rounded bg-blue-600 flex items-center justify-center font-bold text-white text-sm">W</div>
              <span className="font-semibold text-sm text-white truncate">{me?.tenant?.name || "WorkPulse"}</span>
            </div>
          )}
          <button onClick={() => setSidebarOpen(!sidebarOpen)} className="p-1 hover:bg-slate-800 rounded" aria-label="Toggle sidebar">
            {sidebarOpen ? <X className="w-4 h-4" /> : <Menu className="w-4 h-4" />}
          </button>
        </div>
        <nav className="flex-1 overflow-y-auto py-2 space-y-0.5 px-2">
          {navItems.map((item) => {
            const Icon = item.icon;
            const isActive = active === item.key;
            return (
              <button key={item.key} onClick={() => setActive(item.key)}
                className={`w-full flex items-center gap-2.5 px-2.5 py-2 rounded-md text-xs font-medium transition ${
                  isActive ? "bg-blue-600 text-white" : "text-slate-300 hover:bg-[#19315c] hover:text-white"
                }`}>
                <Icon className="w-4 h-4 shrink-0" />
                {sidebarOpen && <span className="truncate">{item.label}</span>}
              </button>
            );
          })}
        </nav>
        {sidebarOpen && (
          <div className="p-3 border-t border-slate-800 text-[11px] text-slate-400">
            <div className="font-medium text-slate-200 truncate">{me?.user?.fullName || "User"}</div>
            <div className="truncate">{me?.user?.roleCode} • {me?.tenant?.code}</div>
          </div>
        )}
      </aside>

      {/* Main Column */}
      <div className="flex-1 flex flex-col min-w-0">
        {/* Synchronized Scope Header */}
        <header className="h-12 bg-[var(--wp-surface)] border-b border-[var(--wp-border)] flex items-center justify-between px-3 gap-2 sticky top-0 z-20">
          <div className="flex items-center gap-2 text-xs min-w-0">
            <span className="font-semibold text-blue-600 hidden sm:inline">FY {fy}</span>
            <select value={year} onChange={(e) => setYear(Number(e.target.value))} className="border border-[var(--wp-border)] rounded px-1.5 py-1 bg-transparent">
              <option value={2025}>2025</option><option value={2026}>2026</option><option value={2027}>2027</option>
            </select>
            <select value={month} onChange={(e) => setMonth(Number(e.target.value))} className="border border-[var(--wp-border)] rounded px-1.5 py-1 bg-transparent">
              {Array.from({ length: 12 }, (_, i) => i + 1).map((m) => (
                <option key={m} value={m}>{new Date(2026, m - 1, 1).toLocaleString("en", { month: "short" })}</option>
              ))}
            </select>
            <div className="relative hidden md:block">
              <Search className="w-3.5 h-3.5 text-slate-400 absolute left-2 top-1/2 -translate-y-1/2" />
              <input value={search} onChange={(e) => setSearch(e.target.value)} placeholder="Search scope..."
                className="pl-7 pr-2 py-1 text-xs border border-[var(--wp-border)] rounded bg-transparent w-48 focus:ring-1 focus:ring-blue-500 outline-none" />
            </div>
          </div>

          <div className="flex items-center gap-1.5 text-xs">
            <button onClick={loadWorkspace} title={t.refresh} className="p-1.5 rounded hover:bg-slate-100 dark:hover:bg-slate-800">
              <RefreshCw className={`w-4 h-4 ${loading ? "animate-spin text-blue-600" : ""}`} />
            </button>
            <button onClick={() => setCompact(!compact)} className="px-2 py-1 border border-[var(--wp-border)] rounded hidden sm:inline hover:bg-slate-100 dark:hover:bg-slate-800" title="Density">
              <Layers className="w-3.5 h-3.5 inline mr-1" />{compact ? "Compact" : "Comfy"}
            </button>
            <select value={lang} onChange={(e) => setLang(e.target.value as Lang)} className="border border-[var(--wp-border)] rounded px-1.5 py-1 bg-transparent">
              <option value="en">EN</option><option value="hi">हिं</option><option value="mr">मरा</option>
            </select>
            <button onClick={() => setDark(!dark)} className="p-1.5 rounded hover:bg-slate-100 dark:hover:bg-slate-800" aria-label="Toggle theme">
              {dark ? <Sun className="w-4 h-4" /> : <Moon className="w-4 h-4" />}
            </button>
            <button onClick={() => setActive("audit")} className="p-1.5 rounded hover:bg-slate-100 dark:hover:bg-slate-800" title="Alerts">
              <Bell className="w-4 h-4" />
            </button>
            <button onClick={() => setActive("payroll")} className="p-1.5 rounded hover:bg-slate-100 dark:hover:bg-slate-800" title="Approvals">
              <CheckSquare className="w-4 h-4" />
            </button>
            <button onClick={handleLogout} className="flex items-center gap-1 px-2 py-1 text-red-600 hover:bg-red-50 dark:hover:bg-red-950 rounded">
              <LogOut className="w-3.5 h-3.5" /><span className="hidden sm:inline">{t.signOut}</span>
            </button>
          </div>
        </header>

        {/* Toast */}
        {statusMsg && (
          <div className={`mx-4 mt-3 px-3 py-2 rounded-lg text-xs flex items-center justify-between border ${
            statusMsg.type === "err" ? "bg-red-50 text-red-700 border-red-200" : "bg-emerald-50 text-emerald-700 border-emerald-200"
          }`}>
            <span className="flex items-center gap-2">
              {statusMsg.type === "err" ? <AlertTriangle className="w-4 h-4" /> : <CheckCircle2 className="w-4 h-4" />}
              {statusMsg.text}
            </span>
            <button onClick={() => setStatusMsg(null)}><X className="w-3.5 h-3.5" /></button>
          </div>
        )}

        {/* Workspace Content */}
        <main className="flex-1 p-4 space-y-4 overflow-x-hidden">
          <div className="flex items-center justify-between">
            <div className="flex items-center gap-1.5 text-xs text-[var(--wp-muted)]">
              <span>WorkPulse</span><ChevronRight className="w-3 h-3" />
              <span className="font-semibold text-[var(--wp-text)] capitalize">{active}</span>
            </div>
            <span className="text-[11px] text-[var(--wp-muted)] flex items-center gap-1">
              <Clock className="w-3 h-3" /> Period: {year}-{String(month).padStart(2, "0")}
            </span>
          </div>

          {active === "dashboard" && (
            <div className="space-y-4">
              <div className="grid grid-cols-2 lg:grid-cols-5 gap-3">
                <KpiCard title={t.activeEmployees} value={String(dashboard?.employees?.active ?? 0)} sub={`Total: ${dashboard?.employees?.total ?? 0}`} onClick={() => setActive("employees")} />
                <KpiCard title={t.missingUan} value={String(dashboard?.employees?.missingUan ?? 0)} sub={`KYC Pending: ${dashboard?.employees?.pendingKyc ?? 0}`} warn onClick={() => setActive("employees")} />
                <KpiCard title={t.totalCtc} value={fmtCurrency(dashboard?.payroll?.totalCtc)} sub={`Runs: ${dashboard?.payroll?.runs ?? 0}`} onClick={() => setActive("payroll")} />
                <KpiCard title={t.directMargin} value={fmtCurrency(dashboard?.payroll?.totalMargin)} sub="Excl. pass-through tax" ok onClick={() => setActive("invoices")} />
                <KpiCard title={t.outstanding} value={fmtCurrency(dashboard?.billing?.outstanding)} sub={`Invoices: ${dashboard?.billing?.invoices ?? 0}`} onClick={() => setActive("invoices")} />
              </div>

              <div className="grid grid-cols-1 lg:grid-cols-2 gap-4">
                <Panel title="Safe Payroll Formula Sandbox (No eval / Zero SQL)">
                  <div className="space-y-2 text-xs">
                    <div className="flex gap-2">
                      <input value={formulaExpr} onChange={(e) => setFormulaExpr(e.target.value)}
                        className="flex-1 px-2.5 py-1.5 border border-[var(--wp-border)] rounded font-mono bg-transparent" />
                      <button onClick={handleFormulaTest} className="px-3 py-1.5 bg-blue-600 text-white rounded font-medium hover:bg-blue-700">Evaluate</button>
                    </div>
                    <p className="text-[var(--wp-muted)]">Vars: BASIC=26000, PAID_DAYS=24, DIVISOR=26, OT_HRS=2, OT_RATE=150</p>
                    {formulaResult && <div className="p-2 bg-emerald-50 dark:bg-emerald-950/40 text-emerald-700 dark:text-emerald-300 rounded font-mono font-semibold tabular-nums">Result = {formulaResult}</div>}
                  </div>
                </Panel>

                <Panel title="Tenant-Scoped Read-Only AI Assistant">
                  <div className="space-y-2 text-xs">
                    <div className="flex gap-2">
                      <input value={aiPrompt} onChange={(e) => setAiPrompt(e.target.value)}
                        className="flex-1 px-2.5 py-1.5 border border-[var(--wp-border)] rounded bg-transparent" />
                      <button onClick={handleAiQuery} className="px-3 py-1.5 bg-blue-600 text-white rounded font-medium hover:bg-blue-700">Ask</button>
                    </div>
                    {aiReply && <div className="p-2 bg-slate-50 dark:bg-slate-800/60 rounded border border-[var(--wp-border)]">{aiReply}</div>}
                    <p className="text-[11px] text-[var(--wp-muted)]">PII redacted. Never modifies salary math, approvals, filings, or payments.</p>
                  </div>
                </Panel>
              </div>
            </div>
          )}

          {active === "employees" && (
            <Panel title="Employees" action={
              <button onClick={() => setShowNewEmp(!showNewEmp)} className="px-2.5 py-1 bg-blue-600 text-white text-xs rounded flex items-center gap-1 hover:bg-blue-700">
                <Plus className="w-3.5 h-3.5" /> Add Employee
              </button>
            }>
              {showNewEmp && (
                <form onSubmit={handleCreateEmployee} className="mb-4 p-3 rounded border border-[var(--wp-border)] bg-slate-50 dark:bg-slate-900 grid grid-cols-2 md:grid-cols-4 gap-2 text-xs">
                  <input required placeholder="Emp Code *" value={empForm.employeeCode} onChange={(e) => setEmpForm({ ...empForm, employeeCode: e.target.value })} className="px-2 py-1 border rounded bg-transparent" />
                  <input required placeholder="First Name *" value={empForm.firstName} onChange={(e) => setEmpForm({ ...empForm, firstName: e.target.value })} className="px-2 py-1 border rounded bg-transparent" />
                  <input placeholder="Last Name" value={empForm.lastName} onChange={(e) => setEmpForm({ ...empForm, lastName: e.target.value })} className="px-2 py-1 border rounded bg-transparent" />
                  <input placeholder="Designation" value={empForm.designation} onChange={(e) => setEmpForm({ ...empForm, designation: e.target.value })} className="px-2 py-1 border rounded bg-transparent" />
                  <input placeholder="Monthly Gross" type="number" value={empForm.monthlyGross} onChange={(e) => setEmpForm({ ...empForm, monthlyGross: e.target.value })} className="px-2 py-1 border rounded bg-transparent" />
                  <input placeholder="Monthly Billing" type="number" value={empForm.monthlyBillingRate} onChange={(e) => setEmpForm({ ...empForm, monthlyBillingRate: e.target.value })} className="px-2 py-1 border rounded bg-transparent" />
                  <input placeholder="Divisor" type="number" value={empForm.salaryDivisor} onChange={(e) => setEmpForm({ ...empForm, salaryDivisor: e.target.value })} className="px-2 py-1 border rounded bg-transparent" />
                  <button type="submit" className="bg-blue-600 text-white rounded font-medium">Save Employee</button>
                </form>
              )}
              <DataTable pad={pad} columns={["Code", "Name", "Designation", "Type", "Gross", "Billing", "PAN", "Aadhaar", "Status"]}
                rows={employees.filter((e) => !search || String(e.fullName || "").toLowerCase().includes(search.toLowerCase())).map((e) => [
                  String(e.employeeCode ?? ""),
                  String(e.fullName ?? ""),
                  String(e.designation ?? "-"),
                  e.internalOnly ? "INTERNAL" : "CLIENT",
                  fmtCurrency(e.monthlyGross as string),
                  fmtCurrency(e.monthlyBillingRate as string),
                  String(e.panMasked ?? "-"),
                  String(e.aadhaarMasked ?? "-"),
                  <StatusPill key={String(e.id)} status={String(e.status ?? "ACTIVE")} />,
                ])} />
            </Panel>
          )}

          {active === "payroll" && (
            <div className="space-y-4">
              <Panel title="Payroll Runs" action={
                <button onClick={handleCalculatePayroll} className="px-3 py-1 bg-blue-600 text-white text-xs rounded font-medium hover:bg-blue-700 flex items-center gap-1">
                  <DollarSign className="w-3.5 h-3.5" /> Run Payroll ({year}-{String(month).padStart(2, "0")})
                </button>
              }>
                <DataTable pad={pad} columns={["Run Code", "Period", "Count", "Gross", "Net", "CTC", "Billing", "Margin", "State", "Approval", "Published", "Payment", "Actions"]}
                  rows={runs.map((r) => [
                    String(r.runCode), `${r.periodYear}-${String(r.periodMonth).padStart(2, "0")}`, String(r.employeeCount),
                    fmtCurrency(r.totalGross as string), fmtCurrency(r.totalNet as string), fmtCurrency(r.totalCtc as string),
                    fmtCurrency(r.totalBilling as string), fmtCurrency(r.totalMargin as string),
                    <StatusPill key={`s-${r.id}`} status={String(r.state)} />,
                    <StatusPill key={`a-${r.id}`} status={String(r.approvalStatus)} />,
                    <StatusPill key={`p-${r.id}`} status={String(r.publicationStatus)} />,
                    <StatusPill key={`pm-${r.id}`} status={String(r.paymentStatus)} />,
                    <div key={`act-${r.id}`} className="flex gap-1">
                      <button onClick={() => handleRunAction(String(r.id), "approve")} className="px-1.5 py-0.5 text-[10px] bg-emerald-600 text-white rounded" title="Approve">Approve</button>
                      <button onClick={() => handleRunAction(String(r.id), "lock")} className="px-1.5 py-0.5 text-[10px] bg-slate-700 text-white rounded" title="Lock"><Lock className="w-3 h-3" /></button>
                      <button onClick={() => handleRunAction(String(r.id), "publish")} className="px-1.5 py-0.5 text-[10px] bg-blue-600 text-white rounded" title="Publish"><Send className="w-3 h-3" /></button>
                      <button onClick={() => handleRunAction(String(r.id), "payment-batch")} className="px-1.5 py-0.5 text-[10px] bg-amber-600 text-white rounded" title="Generate Bank File">Batch</button>
                    </div>,
                  ])} />
              </Panel>

              <Panel title="Latest Paysheets Breakdown (64-Column Snapshot Engine)">
                <DataTable pad={pad} columns={["#", "Code", "Name", "Client", "Paid", "Billable", "OT Hrs", "Earned Base", "OT Pay", "Gross", "Deductions", "Net", "CTC", "Billing", "Margin"]}
                  rows={selectedRunSheets.map((s) => [
                    String(s.serialNo), String(s.employeeCode), String(s.employeeName), String(s.clientName ?? "INTERNAL"),
                    String(s.paidDays), String(s.billableDays), String(s.otHours),
                    fmtCurrency(s.earnedBasic as string), fmtCurrency(s.otAmount as string), fmtCurrency(s.grossEarnings as string),
                    fmtCurrency(s.totalDeductions as string), fmtCurrency(s.netSalary as string), fmtCurrency(s.totalCtc as string),
                    fmtCurrency(s.billingAmount as string), fmtCurrency(s.directMargin as string),
                  ])} />
              </Panel>
            </div>
          )}

          {active === "customer" && <Panel title="Clients & Sites"><DataTable pad={pad} columns={["Code", "Name", "Site", "State", "GSTIN", "Status"]} rows={clients.map((c) => [String(c.code), String(c.name), String(c.siteName ?? "-"), String(c.state ?? "-"), String(c.gstin ?? "-"), <StatusPill key={String(c.id)} status={String(c.status)} />])} /></Panel>}
          {active === "onboarding" && <Panel title="Onboarding Candidates"><DataTable pad={pad} columns={["Code", "Full Name", "Position", "KYC", "Bank", "Status"]} rows={candidates.map((c) => [String(c.candidateCode), String(c.fullName), String(c.positionApplied ?? "-"), <StatusPill key={`k-${c.id}`} status={String(c.aadhaarKycStatus)} />, <StatusPill key={`b-${c.id}`} status={String(c.bankVerifyStatus)} />, <StatusPill key={`s-${c.id}`} status={String(c.status)} />])} /></Panel>}
          {active === "contracts" && <Panel title="Client Contracts (15-Tab Versioned Registry)"><DataTable pad={pad} columns={["Number", "Title", "Type", "Basis", "Divisor", "Version", "Status"]} rows={contracts.map((c) => [String(c.contractNumber), String(c.title), String(c.contractType), String(c.salaryBasis), String(c.divisorDays), `v${c.currentVersionNo}`, <StatusPill key={String(c.id)} status={String(c.status)} />])} /></Panel>}
          {active === "attendance" && <Panel title={`Attendance (${year}-${String(month).padStart(2, "0")})`}><DataTable pad={pad} columns={["Employee ID", "Divisor", "Present", "Paid", "Billable", "OT Hrs", "Status", "Locked"]} rows={attendance.map((a) => [String(a.employeeId).slice(0, 8), String(a.salaryDays), String(a.presentDays), String(a.paidDays), String(a.billableDays), String(a.otHours), <StatusPill key={String(a.id)} status={String(a.status)} />, a.locked ? "YES" : "NO"])} /></Panel>}
          {active === "invoices" && <Panel title="Invoices & Receivables"><DataTable pad={pad} columns={["Number", "Period", "Taxable", "CGST", "SGST", "Total", "Outstanding", "Status"]} rows={invoices.map((i) => [String(i.invoiceNumber), `${i.periodYear}-${String(i.periodMonth).padStart(2, "0")}`, fmtCurrency(i.taxableValue as string), fmtCurrency(i.cgstAmount as string), fmtCurrency(i.sgstAmount as string), fmtCurrency(i.totalAmount as string), fmtCurrency(i.outstandingAmount as string), <StatusPill key={String(i.id)} status={String(i.status)} />])} /></Panel>}
          {active === "reports" && <Panel title="Payroll Report Center (18 Mandatory Entries)"><DataTable pad={pad} columns={["ID", "Report Name", "Variants"]} rows={reports.map((r) => [String(r.id), String(r.name), Array.isArray(r.variants) ? r.variants.join(", ") : ""])} /></Panel>}
          {active === "compliance" && (
            <div className="space-y-4">
              <Panel title="Effective-Dated Statutory Rule Registry"><DataTable pad={pad} columns={["Act", "Rule Name", "Jurisdiction", "Effective From", "Verified"]} rows={rules.map((r) => [String(r.actCode), String(r.ruleName), String(r.jurisdiction), String(r.effectiveFrom), <StatusPill key={String(r.id)} status={r.verified ? "VERIFIED" : "NEEDS_REVIEW"} />])} /></Panel>
              <Panel title="State Statutory Form Templates"><DataTable pad={pad} columns={["Jurisdiction", "Form", "Title", "Verification Status"]} rows={stateForms.map((f, i) => [String(f.jurisdiction), String(f.formCode), String(f.title), <StatusPill key={i} status={String(f.status)} />])} /></Panel>
            </div>
          )}
          {active === "documents" && <Panel title="Documents, Letters & PDF Splitter"><p className="text-xs text-[var(--wp-muted)]">Connected to <code>POST /api/v1/documents/generate</code>, <code>POST /api/v1/documents/split-pdf</code> (collision &amp; page-count validation), and streaming <code>GET /api/v1/documents/export/paysheets-xlsx</code>.</p></Panel>}
          {active === "procurement" && (
            <div className="grid grid-cols-1 lg:grid-cols-2 gap-4">
              <Panel title="Vendors"><DataTable pad={pad} columns={["Code", "Name", "GSTIN", "Status"]} rows={vendors.map((v) => [String(v.code), String(v.name), String(v.gstin ?? "-"), <StatusPill key={String(v.id)} status={String(v.status)} />])} /></Panel>
              <Panel title="Inventory Ledger"><DataTable pad={pad} columns={["Item Code", "Name", "Warehouse", "Closing Qty", "Unit"]} rows={inventory.map((i) => [String(i.itemCode), String(i.name), String(i.warehouse), String(i.closingQty), String(i.unit)])} /></Panel>
            </div>
          )}
          {active === "extras" && <Panel title="Extras (Helpdesk, Announcements, Training, Incidents, Goals)"><DataTable pad={pad} columns={["Module", "Title", "Priority", "Status"]} rows={extras.map((x) => [String(x.moduleType), String(x.title), String(x.priority), <StatusPill key={String(x.id)} status={String(x.status)} />])} /></Panel>}
          {active === "integrations" && <Panel title="External Integrations (Offline-Safe)"><DataTable pad={pad} columns={["Provider", "State", "Setup Guidance"]} rows={integrations.map((g, i) => [String(g.provider), <StatusPill key={i} status={String(g.state)} />, String(g.setupHint)])} /></Panel>}
          {active === "agency" && <Panel title="Agency Profile, Zones, Branches, Banks & Attributes"><p className="text-xs text-[var(--wp-muted)]">Connected to <code>/api/v1/agency/*</code>, <code>/api/v1/attributes</code>, and concurrency-safe <code>/api/v1/attributes/number-series/next</code>. Active FY: {fy}</p></Panel>}
          {active === "audit" && <Panel title="Tamper-Evident Hash-Chained Audit Log"><DataTable pad={pad} columns={["Module", "Action", "Target", "Actor", "Hash (prefix)", "Timestamp"]} rows={auditLogs.map((l) => [String(l.module), String(l.action), String(l.targetType ?? "-"), String(l.actorName ?? "SYSTEM"), String(l.entryHash ?? "").slice(0, 12), String(l.createdAt ?? "").slice(0, 19)])} /></Panel>}
        </main>

        {/* Footer */}
        <footer className="h-9 px-4 border-t border-[var(--wp-border)] bg-[var(--wp-surface)] flex items-center justify-between text-[11px] text-[var(--wp-muted)]">
          <span>WorkPulse v1.0.0 • Terms • Privacy • Help</span>
          <span className="flex items-center gap-1.5"><Globe className="w-3 h-3 text-emerald-500" /> System Operational</span>
        </footer>
      </div>
    </div>
  );
}

function KpiCard({ title, value, sub, warn, ok, onClick }: { title: string; value: string; sub: string; warn?: boolean; ok?: boolean; onClick: () => void }) {
  return (
    <button onClick={onClick} className="text-left p-3 rounded-lg bg-[var(--wp-surface)] border border-[var(--wp-border)] hover:border-blue-500 transition shadow-xs">
      <div className="text-[11px] text-[var(--wp-muted)] font-medium truncate">{title}</div>
      <div className={`text-lg font-bold mt-0.5 tabular-nums truncate ${warn ? "text-amber-600" : ok ? "text-emerald-600" : ""}`}>{value}</div>
      <div className="text-[10px] text-[var(--wp-muted)] mt-0.5">{sub}</div>
    </button>
  );
}

function Panel({ title, action, children }: { title: string; action?: React.ReactNode; children: React.ReactNode }) {
  return (
    <section className="rounded-lg bg-[var(--wp-surface)] border border-[var(--wp-border)] overflow-hidden">
      <div className="px-3.5 py-2.5 border-b border-[var(--wp-border)] flex items-center justify-between gap-2">
        <h2 className="text-xs font-semibold tracking-wide uppercase text-[var(--wp-muted)]">{title}</h2>
        {action}
      </div>
      <div className="p-3.5">{children}</div>
    </section>
  );
}

function DataTable({ columns, rows, pad }: { columns: string[]; rows: Array<Array<React.ReactNode>>; pad: string }) {
  if (rows.length === 0) {
    return <div className="text-center py-8 text-xs text-[var(--wp-muted)] border border-dashed border-[var(--wp-border)] rounded-lg">No records found for current scope.</div>;
  }
  return (
    <div className="overflow-x-auto border border-[var(--wp-border)] rounded-lg">
      <table className="w-full text-xs border-collapse">
        <thead className="bg-slate-50 dark:bg-slate-900/70 sticky top-0">
          <tr>
            {columns.map((c) => (
              <th key={c} className={`${pad} text-left font-semibold text-[var(--wp-muted)] border-b border-[var(--wp-border)] whitespace-nowrap`}>{c}</th>
            ))}
          </tr>
        </thead>
        <tbody>
          {rows.map((r, idx) => (
            <tr key={idx} className="hover:bg-slate-50 dark:hover:bg-slate-800/40 border-b last:border-b-0 border-[var(--wp-border)]">
              {r.map((cell, cIdx) => (
                <td key={cIdx} className={`${pad} whitespace-nowrap tabular-nums`}>{cell}</td>
              ))}
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

function StatusPill({ status }: { status: string }) {
  const s = status.toUpperCase();
  const cls =
    ["ACTIVE", "APPROVED", "PUBLISHED", "PAID", "VERIFIED", "CONVERTED", "READY"].includes(s)
      ? "bg-emerald-50 text-emerald-700 border-emerald-200 dark:bg-emerald-950/50 dark:text-emerald-300 dark:border-emerald-800"
      : ["LOCKED", "ISSUED", "SUBMITTED", "CALCULATED", "GENERATED"].includes(s)
      ? "bg-blue-50 text-blue-700 border-blue-200 dark:bg-blue-950/50 dark:text-blue-300 dark:border-blue-800"
      : ["REJECTED", "FAILED", "UNAVAILABLE", "BLOCKED"].includes(s)
      ? "bg-red-50 text-red-700 border-red-200 dark:bg-red-950/50 dark:text-red-300 dark:border-red-800"
      : "bg-amber-50 text-amber-700 border-amber-200 dark:bg-amber-950/50 dark:text-amber-300 dark:border-amber-800";
  return <span className={`inline-flex items-center px-1.5 py-0.5 text-[10px] font-medium border rounded ${cls}`}>{s}</span>;
}
