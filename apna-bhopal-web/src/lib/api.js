import axios from "axios";
import { authStore } from "@/features/auth/authStore";

/**
 * One Axios instance for every backend call.
 * Requests are relative (/api/...): the Vite dev proxy routes them to
 * apna-bhopal (8081) or review-service (8082). See vite.config.ts.
 */
export const api = axios.create({
  baseURL: "",
  timeout: 20000,
  headers: { "Content-Type": "application/json" },
});
// Attach the JWT to every request.
api.interceptors.request.use((config) => {
  const token = authStore.getToken();
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});
// 401 = token missing/expired: log out and tell the app (it redirects to login).
api.interceptors.response.use(
  (res) => res,
  (error) => {
    if (error.response?.status === 401 && authStore.getToken()) {
      authStore.clear();
      window.dispatchEvent(new CustomEvent("auth:expired"));
    }
    return Promise.reject(error);
  },
);

/** Human-readable message from a backend error ({"error": "..."}) or a network failure. */
export function errorMessage(err, fallback = "Kuch galat ho gaya, dobara koshish karein") {
  if (axios.isAxiosError(err)) {
    const data = err.response?.data;
    if (data?.error) return data.error;
    if (data?.message) return data.message;
    if (!err.response) return "Server se connect nahi ho paya. Kya backend chal raha hai?";
    if (err.response.status === 403) return "Aapko iski permission nahi hai";
    if (err.response.status === 404) return "Ye cheez nahi mili";
  }
  if (err instanceof Error && err.message) return err.message;
  return fallback;
}
