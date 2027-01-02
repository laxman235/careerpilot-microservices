// WHAT: CareerPilot UI — job listing, search, create and close.
// WHY: Shows the full job-service flow end to end for recruiters/demo.
// HOW: Local React state only (no router needed yet); every action calls
//      jobsApi, then reloads the list so the screen matches the backend.
import { FormEvent, useCallback, useEffect, useState } from 'react';
import { Job, WorkMode, jobsApi } from './api';

const emptyForm = {
  title: '', company: '', location: '', workMode: 'HYBRID' as WorkMode,
  minExperienceYears: 3, skills: '', description: '',
};

export default function App() {
  const [jobs, setJobs] = useState<Job[]>([]);
  const [keyword, setKeyword] = useState('');
  const [location, setLocation] = useState('');
  const [skill, setSkill] = useState('');
  const [onlyOpen, setOnlyOpen] = useState(true);
  const [form, setForm] = useState(emptyForm);
  const [error, setError] = useState('');
  const [notice, setNotice] = useState('');
  const [loading, setLoading] = useState(false);

  const load = useCallback(async () => {
    setLoading(true); setError('');
    try { setJobs(await jobsApi.search(keyword, location, skill, onlyOpen)); }
    catch (e) { setError(e instanceof Error ? e.message : 'Could not load jobs'); }
    finally { setLoading(false); }
  }, [keyword, location, skill, onlyOpen]);

  useEffect(() => { void load(); }, [load]);

  async function onCreate(event: FormEvent) {
    event.preventDefault(); setError(''); setNotice('');
    try {
      await jobsApi.create({
        ...form,
        skills: form.skills.split(',').map((s) => s.trim()).filter(Boolean),
      });
      setForm(emptyForm); setNotice('Job created.'); await load();
    } catch (e) { setError(e instanceof Error ? e.message : 'Create failed'); }
  }

  async function onClose(id: number) {
    setError(''); setNotice('');
    try { await jobsApi.close(id); setNotice('Job closed.'); await load(); }
    catch (e) { setError(e instanceof Error ? e.message : 'Close failed'); }
  }

  return (
    <main className="page">
      <header>
        <h1>CareerPilot</h1>
        <p>Java jobs, matched to your skills. Powered by job-service.</p>
      </header>

      {error && <p className="banner error">{error}</p>}
      {notice && <p className="banner ok">{notice}</p>}

      <section className="card">
        <h2>Search jobs</h2>
        <div className="row">
          <input placeholder="Keyword (e.g. Java)" value={keyword}
            onChange={(e) => setKeyword(e.target.value)} />
          <input placeholder="Location (e.g. Pune)" value={location}
            onChange={(e) => setLocation(e.target.value)} />
          <input placeholder="Skill (e.g. Kafka)" value={skill}
            onChange={(e) => setSkill(e.target.value)} />
          <label className="check">
            <input type="checkbox" checked={onlyOpen}
              onChange={(e) => setOnlyOpen(e.target.checked)} /> Open only
          </label>
        </div>
      </section>

      <section>
        <h2>{loading ? 'Loading…' : `${jobs.length} job(s)`}</h2>
        {jobs.length === 0 && !loading && (
          <p className="muted">No jobs yet. Create one below, or check job-service is running.</p>
        )}
        <div className="grid">
          {jobs.map((job) => (
            <article className="card job" key={job.id}>
              <div className="row between">
                <h3>{job.title}</h3>
                <span className={job.status === 'OPEN' ? 'badge open' : 'badge closed'}>
                  {job.status}
                </span>
              </div>
              <p className="muted">
                {job.company} · {job.location} · {job.workMode} · {job.minExperienceYears}+ yrs
              </p>
              <p>{job.description}</p>
              <p>{job.skills.map((s) => <span className="chip" key={s}>{s}</span>)}</p>
              {job.status === 'OPEN' && (
                <button onClick={() => void onClose(job.id)}>Close job</button>
              )}
            </article>
          ))}
        </div>
      </section>

      <section className="card">
        <h2>Post a job</h2>
        <form onSubmit={onCreate} className="form">
          <input required placeholder="Title" value={form.title}
            onChange={(e) => setForm({ ...form, title: e.target.value })} />
          <input required placeholder="Company" value={form.company}
            onChange={(e) => setForm({ ...form, company: e.target.value })} />
          <input required placeholder="Location" value={form.location}
            onChange={(e) => setForm({ ...form, location: e.target.value })} />
          <select value={form.workMode}
            onChange={(e) => setForm({ ...form, workMode: e.target.value as WorkMode })}>
            <option>REMOTE</option><option>HYBRID</option><option>ONSITE</option>
          </select>
          <input type="number" min={0} value={form.minExperienceYears}
            onChange={(e) => setForm({ ...form, minExperienceYears: Number(e.target.value) })} />
          <input placeholder="Skills, comma separated" value={form.skills}
            onChange={(e) => setForm({ ...form, skills: e.target.value })} />
          <textarea placeholder="Description" value={form.description}
            onChange={(e) => setForm({ ...form, description: e.target.value })} />
          <button type="submit">Create job</button>
        </form>
      </section>
    </main>
  );
}
