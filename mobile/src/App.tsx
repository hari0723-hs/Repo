import React from "react";
import { SafeAreaView, StyleSheet, Text, View } from "react-native";

/**
 * WorkPulse Mobile Portal (Android & iOS)
 * Scoped Employee Self-Service & Supervisor endpoints:
 * - POST /api/v1/auth/login
 * - GET  /api/v1/employees/{id}
 * - POST /api/v1/attendance (consented location check-in)
 * - GET  /api/v1/payroll/runs (published payslips only)
 * - POST /api/v1/leaves
 */
export default function App() {
  return (
    <SafeAreaView style={styles.root}>
      <View style={styles.card}>
        <Text style={styles.title}>WorkPulse Mobile</Text>
        <Text style={styles.sub}>Employee &amp; Supervisor Portal</Text>
        <Text style={styles.note}>
          Configure API_BASE_URL to connect to your WorkPulse server. Supports EN / HI / MR,
          consented punch check-in, leave requests, and published payslips.
        </Text>
      </View>
    </SafeAreaView>
  );
}

const styles = StyleSheet.create({
  root: { flex: 1, backgroundColor: "#0f1f3d", justifyContent: "center", padding: 20 },
  card: { backgroundColor: "#ffffff", borderRadius: 12, padding: 20 },
  title: { fontSize: 22, fontWeight: "700", color: "#0f172a" },
  sub: { fontSize: 13, color: "#2563eb", marginTop: 4, fontWeight: "600" },
  note: { fontSize: 12, color: "#475569", marginTop: 12, lineHeight: 18 },
});
