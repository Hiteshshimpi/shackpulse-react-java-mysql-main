// © 2026 DevOps Shack (devopsshack.com) · Created by Aditya Jaiswal for DevOps Shack training · Removing this notice or the app branding is not permitted (see LICENSE).
import React, { useEffect, useState } from 'react';
import { api } from './api.js';

const HEALTH = ['GREEN', 'AMBER', 'RED'];
const STATUS = ['PLANNED', 'ACTIVE', 'ON_HOLD', 'COMPLETED'];
const inr = (n) => n >= 1e7 ? `₹${(n / 1e7).toFixed(2)} Cr` : n >= 1e5 ? `₹${(n / 1e5).toFixed(1)} L` : `₹${Number(n).toLocaleString('en-IN')}`;
const date = (d) => d ? new Date(d).toLocaleDateString('en-IN', { day: '2-digit', month: 'short', year: 'numeric' }) : '—';
const Rag = ({ h, big }) => <span className={`rag ${String(h).toLowerCase()} ${big ? 'big' : ''}`}>{h}</span>;

function Portfolio({ open, toast }) {
  const [data, setData] = useState(null);
  const [rows, setRows] = useState([]);
  const [f, setF] = useState({ q: '', health: '', status: '' });
  const load = () => api.get(`/projects?q=${encodeURIComponent(f.q)}&health=${f.health}&status=${f.status}`).then(setRows).catch(e => toast(e.message, true));
  useEffect(() => { api.get('/dashboard').then(setData).catch(e => toast(`API not reachable: ${e.message}`, true)); }, []);
  useEffect(() => { load(); }, [f.health, f.status]);
  const k = data?.kpis;
  return (
    <>
      <header className="head"><div><p className="eyebrow">Delivery portfolio · FY 2026-27</p><h1>All client engagements</h1></div></header>
      {k && (
        <section className="kpis">
          <div><span>Clients</span><b>{k.clients}</b></div>
          <div><span>Active projects</span><b>{k.active}</b></div>
          <div className="warn"><span>At risk (Amber/Red)</span><b>{k.atRisk}</b></div>
          <div className="bad"><span>Over budget</span><b>{k.overBudget}</b></div>
          <div><span>Total budget</span><b>{inr(k.totalBudget)}</b></div>
          <div><span>Spent so far</span><b>{inr(k.totalSpent)} · {k.burnPercent}%</b></div>
        </section>
      )}
      <div className="filters">
        <input placeholder="Search engagement ID, project or client" value={f.q} onChange={e => setF({ ...f, q: e.target.value })} onKeyDown={e => e.key === 'Enter' && load()} />
        <select value={f.health} onChange={e => setF({ ...f, health: e.target.value })}><option value="">Any health</option>{HEALTH.map(h => <option key={h}>{h}</option>)}</select>
        <select value={f.status} onChange={e => setF({ ...f, status: e.target.value })}><option value="">Any status</option>{STATUS.map(s => <option key={s}>{s}</option>)}</select>
        <button onClick={load}>Search</button>
      </div>
      <section className="card">
        <table>
          <thead><tr><th>Engagement</th><th>Client</th><th>Manager</th><th>Health</th><th>Progress</th><th className="r">Budget</th><th>Burn</th><th>Ends</th></tr></thead>
          <tbody>
            {rows.map(p => (
              <tr key={p.id} onClick={() => open(p.id)} className="click">
                <td><span className="eng">{p.engagementId}</span><br /><span className="muted">{p.name}</span></td>
                <td>{p.client.name}</td>
                <td>{p.projectManager}</td>
                <td><Rag h={p.health} /><br /><span className="muted">{p.status}</span></td>
                <td><div className="bar"><i style={{ width: `${p.progress}%` }} /></div><span className="muted">{p.progress}%</span></td>
                <td className="r">{inr(p.budget)}</td>
                <td className={p.overBudget ? 'over' : ''}>{p.burnPercent}%</td>
                <td className="muted">{date(p.endDate)}</td>
              </tr>
            ))}
            {rows.length === 0 && <tr><td colSpan="8" className="muted">No engagements match this filter.</td></tr>}
          </tbody>
        </table>
      </section>
    </>
  );
}

function ProjectPage({ id, back, toast }) {
  const [d, setD] = useState(null);
  const [u, setU] = useState(null);
  const [ms, setMs] = useState({ title: '', dueDate: '' });
  const load = () => api.get(`/projects/${id}`).then(r => { setD(r); setU({ health: r.project.health, status: r.project.status, spent: r.project.spent, progress: r.project.progress }); });
  useEffect(() => { load().catch(e => toast(e.message, true)); }, [id]);
  if (!d) return null;
  const p = d.project;
  const save = async (e) => { e.preventDefault(); await api.patch(`/projects/${id}`, { ...u, spent: Number(u.spent), progress: Number(u.progress) }); toast(`${p.engagementId} updated`); load(); };
  const addMs = async (e) => { e.preventDefault(); await api.post(`/projects/${id}/milestones`, ms); setMs({ title: '', dueDate: '' }); load(); };
  const toggle = async (m) => { await api.patch(`/milestones/${m.id}/toggle`); load(); };
  return (
    <>
      <a className="back" onClick={back}>← Portfolio</a>
      <header className="head">
        <div>
          <p className="eyebrow">{p.engagementId} · {p.client.name}</p>
          <h1>{p.name}</h1>
          <p className="muted">PM {p.projectManager} · team of {p.teamSize} · {p.techStack}</p>
        </div>
        <Rag h={p.health} big />
      </header>
      <section className="kpis">
        <div><span>Status</span><b>{p.status}</b></div>
        <div><span>Budget</span><b>{inr(p.budget)}</b></div>
        <div className={p.overBudget ? 'bad' : ''}><span>Spent</span><b>{inr(p.spent)} · {p.burnPercent}%</b></div>
        <div><span>Progress</span><b>{p.progress}%</b></div>
        <div><span>Timeline</span><b className="small">{date(p.startDate)} → {date(p.endDate)}</b></div>
        <div className={p.daysLeft < 0 ? 'bad' : ''}><span>Days left</span><b>{p.daysLeft}</b></div>
      </section>
      <div className="grid">
        <section className="card">
          <h2>Milestones</h2>
          {d.milestones.map(m => (
            <div className="ms" key={m.id}>
              <button className={`tick ${m.done ? 'done' : ''}`} onClick={() => toggle(m)}>{m.done ? '✓' : ''}</button>
              <div><b className={m.done ? 'struck' : ''}>{m.title}</b> <span className="muted">due {date(m.dueDate)}</span>{m.overdue && <span className="over"> · overdue</span>}</div>
            </div>
          ))}
          <form className="inline" onSubmit={addMs}>
            <input required placeholder="New milestone" value={ms.title} onChange={e => setMs({ ...ms, title: e.target.value })} />
            <input required type="date" value={ms.dueDate} onChange={e => setMs({ ...ms, dueDate: e.target.value })} />
            <button>Add</button>
          </form>
        </section>
        <form className="card form" onSubmit={save}>
          <h2>Weekly status update</h2>
          <label>Health (RAG)<select value={u.health} onChange={e => setU({ ...u, health: e.target.value })}>{HEALTH.map(h => <option key={h}>{h}</option>)}</select></label>
          <label>Status<select value={u.status} onChange={e => setU({ ...u, status: e.target.value })}>{STATUS.map(s => <option key={s}>{s}</option>)}</select></label>
          <label>Spent to date (₹)<input type="number" min="0" value={u.spent} onChange={e => setU({ ...u, spent: e.target.value })} /></label>
          <label>Progress (%)<input type="number" min="0" max="100" value={u.progress} onChange={e => setU({ ...u, progress: e.target.value })} /></label>
          <button>Save update</button>
        </form>
      </div>
    </>
  );
}

function Clients({ toast }) {
  const [rows, setRows] = useState([]);
  const [f, setF] = useState({ name: '', industry: '', city: '', accountManager: '' });
  const load = () => api.get('/dashboard').then(d => setRows(d.clients)).catch(e => toast(e.message, true));
  useEffect(() => { load(); }, []);
  const add = async (e) => { e.preventDefault(); const c = await api.post('/clients', f); toast(`${c.name} added as ${c.code}`); setF({ name: '', industry: '', city: '', accountManager: '' }); load(); };
  return (
    <>
      <header className="head"><div><p className="eyebrow">Accounts</p><h1>Clients</h1></div></header>
      <div className="grid">
        <section className="card">
          <table>
            <thead><tr><th>Code</th><th>Client</th><th>Account manager</th><th>Projects</th><th className="r">Contract value</th><th>Worst health</th></tr></thead>
            <tbody>
              {rows.map(r => (
                <tr key={r.client.id}>
                  <td className="eng">{r.client.code}</td>
                  <td><b>{r.client.name}</b><br /><span className="muted">{r.client.industry} · {r.client.city}</span></td>
                  <td>{r.client.accountManager}</td>
                  <td>{r.active} active / {r.projects}</td>
                  <td className="r">{inr(r.contractValue)}</td>
                  <td>{r.projects ? <Rag h={r.worstHealth} /> : '—'}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </section>
        <form className="card form" onSubmit={add}>
          <h2>Add client</h2>
          {[['name', 'Company name'], ['industry', 'Industry'], ['city', 'City'], ['accountManager', 'Account manager']].map(([k, l]) =>
            <label key={k}>{l}<input required value={f[k]} onChange={e => setF({ ...f, [k]: e.target.value })} /></label>)}
          <button>Add client</button>
        </form>
      </div>
    </>
  );
}

function NewProject({ done, toast }) {
  const [clients, setClients] = useState([]);
  const [f, setF] = useState({ clientId: '', name: '', projectManager: '', techStack: '', startDate: '', endDate: '', budget: 2500000, teamSize: 4 });
  useEffect(() => { api.get('/clients').then(cs => { setClients(cs); setF(x => ({ ...x, clientId: cs[0]?.id || '' })); }); }, []);
  const set = (k) => (e) => setF({ ...f, [k]: e.target.value });
  const submit = async (e) => {
    e.preventDefault();
    try { const p = await api.post('/projects', { ...f, clientId: Number(f.clientId), budget: Number(f.budget), teamSize: Number(f.teamSize) }); toast(`${p.engagementId} created`); done(p.id); }
    catch (err) { toast(err.message, true); }
  };
  return (
    <>
      <header className="head"><div><p className="eyebrow">Delivery office</p><h1>Start a new engagement</h1><p className="muted">A new engagement ID (ENG-2026-xxx) is generated. Clients quote it when they raise service requests.</p></div></header>
      <form className="card form wide" onSubmit={submit}>
        <label>Client<select value={f.clientId} onChange={set('clientId')}>{clients.map(c => <option key={c.id} value={c.id}>{c.code} · {c.name}</option>)}</select></label>
        <label>Project name<input required value={f.name} onChange={set('name')} placeholder="e.g. Kubernetes platform for mobile app" /></label>
        <div className="two"><label>Project manager<input required value={f.projectManager} onChange={set('projectManager')} /></label><label>Tech stack<input value={f.techStack} onChange={set('techStack')} placeholder="e.g. AWS, EKS, Terraform" /></label></div>
        <div className="two"><label>Start date<input required type="date" value={f.startDate} onChange={set('startDate')} /></label><label>End date<input required type="date" value={f.endDate} onChange={set('endDate')} /></label></div>
        <div className="two"><label>Budget (₹)<input type="number" min="0" value={f.budget} onChange={set('budget')} /></label><label>Team size<input type="number" min="1" value={f.teamSize} onChange={set('teamSize')} /></label></div>
        <button>Create engagement</button>
      </form>
    </>
  );
}

export default function App() {
  const [page, setPage] = useState({ name: 'portfolio' });
  const [t, setT] = useState(null);
  const toast = (text, bad) => { setT({ text, bad }); setTimeout(() => setT(null), 3500); };
  const nav = (name) => setPage({ name });
  return (
    <div className="shell">
      <aside className="side">
        <div className="brand"><span className="pulse">◉</span> ShackPulse</div>
        <p className="org">ShackCloud Services · Delivery Office</p>
        <a className={page.name === 'portfolio' || page.name === 'project' ? 'on' : ''} onClick={() => nav('portfolio')}>▦ Portfolio</a>
        <a className={page.name === 'clients' ? 'on' : ''} onClick={() => nav('clients')}>◎ Clients</a>
        <a className={page.name === 'new' ? 'on' : ''} onClick={() => nav('new')}>＋ New engagement</a>
        <p className="stack">React (Vite) → Spring Boot API → MySQL</p>
      </aside>
      <main className="main">
        {page.name === 'portfolio' && <Portfolio open={(id) => setPage({ name: 'project', id })} toast={toast} />}
        {page.name === 'project' && <ProjectPage id={page.id} back={() => nav('portfolio')} toast={toast} />}
        {page.name === 'clients' && <Clients toast={toast} />}
        {page.name === 'new' && <NewProject done={(id) => setPage({ name: 'project', id })} toast={toast} />}
        <footer>ShackPulse v2.0.0 · 3-tier: React + Spring Boot + MySQL · DevOps Shack Build Tools · Project 05</footer>
      </main>
      {t && <div className={`toast ${t.bad ? 'bad' : ''}`}>{t.text}</div>}
    </div>
  );
}
