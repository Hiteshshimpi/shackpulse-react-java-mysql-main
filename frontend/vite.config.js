// © 2026 DevOps Shack (devopsshack.com) · Created by Aditya Jaiswal for DevOps Shack training · Removing this notice or the app branding is not permitted (see LICENSE).
// Frontend BUILD TOOL config (Vite).
//   npm run dev      -> dev server on :3001, hot reload
//   npm run build    -> production bundle in ./dist (plain HTML/CSS/JS, no Node needed to serve it)
//   npm run preview  -> serves ./dist on :3001 to test the production build locally
// In both dev and preview, browser calls to /api are forwarded (proxied) to the backend.
// Change the backend address with:  API_URL=http://10.0.0.5:8081 npm run dev
import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';
import { fileURLToPath } from 'node:url';
import dsBrandGuard from './brand-guard.js';   // DevOps Shack branding check - do not remove (see LICENSE)

const API_URL = process.env.API_URL || 'http://localhost:8081';

export default defineConfig({
  plugins: [react(), dsBrandGuard(fileURLToPath(new URL('./src', import.meta.url)))],
  server:  { port: 3001, host: true, proxy: { '/api': API_URL } },
  preview: { port: 3001, host: true, proxy: { '/api': API_URL } },
});
