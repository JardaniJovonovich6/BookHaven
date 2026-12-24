import process from "node:process";
import { fileURLToPath } from "node:url";
import { defineConfig } from "vite";
import react from "@vitejs/plugin-react";
import tailwindcss from "@tailwindcss/vite";

// https://vite.dev/config/
export default defineConfig({
    plugins: [react(), tailwindcss()],
    server: {
        proxy: {
            "/api/v1": {
                target: process.env.BOOKHAVEN_API_PROXY_TARGET || "http://localhost:8080",
                changeOrigin: true,
                // This request stays on the frontend origin in the browser.
                // The upstream API must see it as a local proxy request.
                configure(proxy) {
                    proxy.on("proxyReq", (request, incoming) => {
                        const { host, origin } = incoming.headers;
                        if (origin === `http://${host}` || origin === `https://${host}`) {
                            request.removeHeader("origin");
                        }
                    });
                },
            },
        },
    },
    resolve: {
        alias: {
            "@": fileURLToPath(new URL("./src", import.meta.url)),
        },
    },
});
