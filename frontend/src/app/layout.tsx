import type { Metadata } from "next";
import "./globals.css";

export const metadata: Metadata = {
  title: "WorkPulse — Enterprise HRMS, Payroll, Manpower & Billing",
  description: "Configurable multi-tenant platform for HRMS, Payroll, Compliance, Attendance, Billing, and Operations",
};

export default function RootLayout({ children }: { children: React.ReactNode }) {
  return (
    <html lang="en" suppressHydrationWarning>
      <body className="antialiased font-sans min-h-screen">{children}</body>
    </html>
  );
}
