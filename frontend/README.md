# CareerPilot Frontend

React + Vite + TypeScript UI for job-service: list/search jobs by keyword,
location and skill, post a job, and close a job.

## Run

1. Start the backend first (from the repo root, needs Java 21 + Maven):
   `mvn -pl common,job-service -am spring-boot:run` — job-service listens on
   http://localhost:8084 (see `job-service/src/main/resources/application.yml`).
2. Start the UI:
   ```bash
   cd frontend
   npm install
   npm run dev
   ```
   Open http://localhost:5173.

In dev, `/api` is proxied to http://localhost:8084 (see `vite.config.ts`), so
no CORS setup is needed. To call another host (gateway/prod), copy
`.env.example` to `.env` and set `VITE_API_BASE_URL`.

## Build

```bash
npm run build   # type-checks, then outputs dist/
npm run preview
```

## Structure

- `src/api.ts` — typed job-service client (ApiResponse envelope, errors).
- `src/App.tsx` — search, listing, create and close screens.
- `src/styles.css` — plain CSS, no framework.
