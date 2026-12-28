// © 2026 DevOps Shack (devopsshack.com) · Created by Aditya Jaiswal for DevOps Shack training · Removing this notice or the app branding is not permitted (see LICENSE).
// Every call goes to a RELATIVE path (/api/...). The frontend never hard-codes the backend host:
// in dev Vite proxies it, in production Nginx proxies it. Same build works in every environment.
async function request(path, options = {}) {
  const res = await fetch(`/api${path}`, {
    headers: { 'Content-Type': 'application/json' },
    ...options,
    body: options.body ? JSON.stringify(options.body) : undefined,
  });
  const text = await res.text();
  const data = text ? JSON.parse(text) : null;
  if (!res.ok) {
    let msg = data && (data.error || data.message || data.detail || data.title);
    if (Array.isArray(msg)) msg = msg.map(d => d.msg || JSON.stringify(d)).join(', ');
    throw new Error(msg || `HTTP ${res.status}`);
  }
  return data;
}
export const api = {
  get: (p) => request(p),
  post: (p, body) => request(p, { method: 'POST', body }),
  patch: (p, body) => request(p, { method: 'PATCH', body }),
  del: (p) => request(p, { method: 'DELETE' }),
};
