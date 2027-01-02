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
const base = import.meta.env.VITE_API_BASE_URL ?? '';

async function request<T>(path: string, init?: RequestInit): Promise<T> {
  const res = await fetch(`${base}${path}`, {
    headers: { 'Content-Type': 'application/json' }, ...init,
  });
  const body = (await res.json().catch(() => null)) as ApiResponse<T> | null;
  if (!res.ok || !body?.success) {
    throw new Error(body?.message || `Request failed (${res.status}). Is job-service running on port 8084?`);
  }
  return body.data;
}

export const jobsApi = {
  search: (keyword = '', location = '', skill = '', onlyOpen = true) => {
    const q = new URLSearchParams({ onlyOpen: String(onlyOpen) });
    if (keyword) q.set('keyword', keyword);
    if (location) q.set('location', location);
    if (skill) q.set('skill', skill);
    return request<Job[]>(`/api/jobs?${q}`);
  },
  create: (job: CreateJob) =>
    request<Job>('/api/jobs', { method: 'POST', body: JSON.stringify(job) }),
  close: (id: number) =>
    request<Job>(`/api/jobs/${id}/close`, { method: 'POST' }),
};
