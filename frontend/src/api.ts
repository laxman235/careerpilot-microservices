// WHAT: Typed client for job-service (/api/jobs).
// WHY: One place owns URLs, the ApiResponse envelope and error handling,
//      so components stay focused on UI and the API contract is interview-clear.
// HOW: fetch + VITE_API_BASE_URL (empty = Vite dev proxy to localhost:8084).
export type WorkMode = 'REMOTE' | 'HYBRID' | 'ONSITE';
export interface Job {
  id: number; title: string; company: string; location: string;
  workMode: WorkMode; minExperienceYears: number; skills: string[];
  description: string; status: 'OPEN' | 'CLOSED'; createdAt: string;
}
export interface CreateJob {
  title: string; company: string; location: string; workMode: WorkMode;
  minExperienceYears: number; skills: string[]; description: string;
}
interface ApiResponse<T> { success: boolean; message?: string; data: T; }
// Live backend on Render; override with VITE_API_BASE_URL for local dev (empty uses Vite proxy).
const base = import.meta.env.VITE_API_BASE_URL ?? 'https://careerpilot-job-service.onrender.com';

async function request<T>(path: string, init?: RequestInit): Promise<T> {
  const res = await fetch(`${base}${path}`, {
    headers: { 'Content-Type': 'application/json', ...(localStorage.getItem('token') ? { Authorization: `Bearer ${localStorage.getItem('token')}` } : {}) }, ...init,
  });
  const body = (await res.json().catch(() => null)) as ApiResponse<T> | null;
  if (path.startsWith('/api/auth/')) { if (!res.ok) throw new Error((body as any)?.message || 'Login failed'); return body as T; }
  if (!res.ok || !body?.success) {
    throw new Error(body?.message || `Request failed (${res.status}). Is job-service running on port 8084?`);
  }
  return body.data;
}


// DEMO FALLBACK (GitHub Pages): the live UI has no backend, so when the API
// is unreachable we serve sample jobs instead of an error screen. Running
// job-service locally (or setting VITE_API_BASE_URL) uses real data.
let demoJobs: Job[] = [
  { id: 1, title: 'Java Backend Developer', company: 'Demo FinTech', location: 'Pune', workMode: 'HYBRID', minExperienceYears: 3, skills: ['Java','Spring Boot','Kafka'], description: 'Demo job shown on the live UI. Run job-service locally for real data.', status: 'OPEN', createdAt: new Date().toISOString() },
  { id: 2, title: 'Microservices Engineer', company: 'Demo Cloud', location: 'Hyderabad', workMode: 'REMOTE', minExperienceYears: 4, skills: ['Java','Microservices','AWS','Docker'], description: 'Demo job shown on the live UI. Run job-service locally for real data.', status: 'OPEN', createdAt: new Date().toISOString() },
  { id: 3, title: 'Full Stack Java Developer', company: 'Demo Product Co', location: 'Mumbai', workMode: 'HYBRID', minExperienceYears: 3, skills: ['Java','Spring Boot','React'], description: 'Demo job shown on the live UI. Run job-service locally for real data.', status: 'OPEN', createdAt: new Date().toISOString() },
];

export const jobsApi = {
  search: (keyword = '', location = '', skill = '', onlyOpen = true) => {
    const q = new URLSearchParams({ onlyOpen: String(onlyOpen) });
    if (keyword) q.set('keyword', keyword);
    if (location) q.set('location', location);
    if (skill) q.set('skill', skill);
    return request<Job[]>(`/api/jobs?${q}`).catch(() =>
      demoJobs.filter(j =>
        (!onlyOpen || j.status === 'OPEN') &&
        (!keyword || `${j.title} ${j.company}`.toLowerCase().includes(keyword.toLowerCase())) &&
        (!location || j.location.toLowerCase().includes(location.toLowerCase())) &&
        (!skill || j.skills.some(s => s.toLowerCase().includes(skill.toLowerCase())))));
  },
  create: (job: CreateJob) =>
    request<Job>('/api/jobs', { method: 'POST', body: JSON.stringify(job) }).catch((e) => { if (e instanceof Error && /Login required|Invalid|already registered/.test(e.message)) throw e;
      const created: Job = { ...job, id: Date.now(), status: 'OPEN', createdAt: new Date().toISOString() };
      demoJobs = [created, ...demoJobs]; return created;
    }),
  close: (id: number) =>
    request<Job>(`/api/jobs/${id}/close`, { method: 'POST' }).catch((e) => { if (e instanceof Error && /Login required|Invalid|already registered/.test(e.message)) throw e;
      demoJobs = demoJobs.map(j => j.id === id ? { ...j, status: 'CLOSED' as const } : j);
      return demoJobs.find(j => j.id === id)!;
    }),
};

// WHAT: Login/register client. WHY: Write APIs need JWT. HOW: token+user in
// localStorage, request() sends Authorization header automatically.
export interface AuthUser { token: string; name: string; email: string; }
export const authApi = {
  login: (email: string, password: string) => request<AuthUser>('/api/auth/login', { method: 'POST', body: JSON.stringify({ email, password }) }),
  register: (name: string, email: string, password: string) => request<AuthUser>('/api/auth/register', { method: 'POST', body: JSON.stringify({ name, email, password }) }),
};
