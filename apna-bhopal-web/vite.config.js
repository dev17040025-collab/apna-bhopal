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

  // The browser thinks it talks to 5173 only, so the Origin header is not needed behind the proxy.
  // Dropping it stops the backend's CORS check from rejecting proxied POST requests.
  const toService = (target) => ({
    target,
    changeOrigin: true,
    configure: (proxy) => proxy.on("proxyReq", (proxyReq) => proxyReq.removeHeader("origin")),
  });

  return {
    plugins: [react(), tailwindcss()],
    resolve: { alias: { "@": fileURLToPath(new URL("./src", import.meta.url)) } },
    // Vitest (npm test): browser-like DOM + jest-dom matchers
    test: {
      environment: "jsdom",
      globals: true,
      setupFiles: "./src/test/setup.js",
    },
    server: {
      port: 5173,
      proxy: {
        // Order matters: the first matching rule wins.
        "^/api/public/[^/]+/businesses/[^/]+/reviews": toService(REVIEWS),
        "/api/user": toService(REVIEWS),
        "/api": toService(MAIN),
        "/uploads": toService(MAIN),
      },
    },
  };
});
