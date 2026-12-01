import { api } from "@/lib/api";
import { loginIdBody } from "@/lib/format";

export const authApi = {
  /** Checks the account fits this login page (Customer/Owner/Admin) before sending an OTP. */
  checkLogin: (id, role) => api.post("/api/auth/check-login", { ...loginIdBody(id), role }).then((r) => r.data),
  sendOtp: (id, role) => api.post("/api/auth/send-otp", { ...loginIdBody(id), role }).then((r) => r.data),
  verifyOtp: (id, otp, role, name) =>
    api.post("/api/auth/verify-otp", { ...loginIdBody(id), otp, role, name: name || undefined }).then((r) => r.data),
  me: () => api.get("/api/auth/me").then((r) => r.data),
};
