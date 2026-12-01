import { defineConfig, loadEnv } from "vite";
import react from "@vitejs/plugin-react";
import tailwindcss from "@tailwindcss/vite";
import { fileURLToPath, URL } from "node:url";

// Dev server proxies API calls to the Spring Boot services, so the browser sees one origin (no CORS needed).
//   apna-bhopal     (businesses, auth, admin, uploads) -> 8081
//   review-service  (reviews)                           -> 8082
export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, process.cwd(), "");
  const MAIN = env.VITE_MAIN_API ?? "http://localhost:8081";
  const REVIEWS = env.VITE_REVIEW_API ?? "http://localhost:8082";

  return {
    plugins: [react(), tailwindcss()],
    resolve: { alias: { "@": fileURLToPath(new URL("./src", import.meta.url)) } },
    server: {
      port: 5173,
      proxy: {
        // Order matters: the first matching rule wins.
        "^/api/public/[^/]+/businesses/[^/]+/reviews": { target: REVIEWS, changeOrigin: true },
        "/api/user": { target: REVIEWS, changeOrigin: true },
        "/api": { target: MAIN, changeOrigin: true },
        "/uploads": { target: MAIN, changeOrigin: true },
      },
    },
  };
});
