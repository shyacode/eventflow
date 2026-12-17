# EventFlow Frontend (Webpack 5 + Babel)

A React 19 frontend built with Webpack 5, Babel, Bootstrap 5, React Router 7, Axios, React Hook Form, and Recharts.

The application uses the burgundy and blush EventFlow design.

This frontend uses Webpack instead of the earlier Vite/Rolldown setup because native binaries from the previous toolchain were blocked by Windows Smart App Control.

**Build and test tools run using JavaScript through Node.js.** The project does not use Vite, Rollup, Rolldown, esbuild, SWC, lightningcss, or Vitest.

The backend, database, and API contracts remain unchanged.

The frontend communicates with the backend at:

`http://localhost:8081/api`

---

## 1. Prerequisites

| Requirement | Purpose |
|---|---|
| Node.js 24.13.1 | Runs the frontend development and build tools |
| npm 11.8.0 | Installs and manages dependencies |
| Java 21 | Required to run the Spring Boot backend |
| PostgreSQL | Stores EventFlow application data |

Node.js 20 or later should also work.

Make sure PostgreSQL and the Spring Boot backend are running before using the frontend.

The backend runs on port `8081`.

The frontend development server uses port `5173`, while the production preview server uses port `4173`.

The backend CORS configuration must allow these frontend origins:

- `http://localhost:5173`
- `http://localhost:4173`

---

## 2. Getting Started

Open Command Prompt or PowerShell.

Navigate to the frontend directory:

```bash
cd path\to\EventFlow\frontend
```

### Check Node.js and npm

```bash
node -v
npm -v
```

Expected versions:

- Node.js: `v24.13.1`
- npm: `11.8.0`

### Install dependencies

```bash
npm install
```

This installs the dependencies listed in `package.json` into `node_modules/`.

The `package-lock.json` file records the exact dependency versions to help maintain consistent installations.

Keep `package-lock.json` in Git.

The `.npmrc` configuration sets `ignore-scripts=true` to prevent dependency installation scripts from running.

### Audit native dependencies

After installing dependencies, run:

```bash
npm run audit:native
```

This checks the project dependencies and installed packages for possible native binaries.

Exit codes:

- `0`: No native dependencies were flagged.
- `1`: Potential native dependencies were flagged.
- `2`: Nothing was available to audit.

If anything is flagged, review the output before proceeding.

For a JSON report, run:

```bash
npm run audit:native:json
```

---

## 3. Running the Application

### Start the development server

```bash
npm start
```

The frontend will be available at:

`http://localhost:5173`

Webpack provides live reloading during development.

If port `5173` is already occupied, the server stops rather than selecting another port because the backend CORS configuration expects this origin.

Press `Ctrl + C` to stop the server.

### Build for production

```bash
npm run build
```

This compiles and optimizes the application into the `dist/` directory.

The output includes:

- `index.html`
- Hashed JavaScript files
- CSS assets
- Other required static assets

### Serve the production build

First, build the application:

```bash
npm run build
```

Then run:

```bash
npm run serve
```

The production preview will be available at:

`http://localhost:4173`

The server supports React Router paths through its single-page application fallback.

### Run frontend tests

```bash
npm test
```

The project uses Jest and jsdom to run frontend tests.

Tests cover API services, UI components, forms, pagination, and theme functionality.

The frontend tests do not require the backend to be running.

---

## 4. Backend API Configuration

The default API base URL is:

`http://localhost:8081/api`

You normally do not need to configure anything.

To use a different API address for one run, set the environment variable before starting or building the application.

**Command Prompt:**

```bat
set API_BASE_URL=http://localhost:8081/api
npm start
```

**PowerShell:**

```powershell
$env:API_BASE_URL="http://localhost:8081/api"
npm start
```

For a production build, use the same environment variable before running:

```bash
npm run build
```

The API URL is embedded during the build or development-server startup.

---

## 5. Project Structure

```text
frontend/
├── package.json
├── package-lock.json
├── .npmrc
├── webpack.config.js
├── babel.config.js
├── jest.config.js
├── public/
│   ├── index.html
│   └── favicon.svg
├── scripts/
│   ├── audit-native-deps.cjs
│   └── serve-dist.cjs
└── src/
    ├── App.jsx
    ├── main.jsx
    ├── components/
    │   ├── common/
    │   ├── forms/
    │   ├── layout/
    │   └── tables/
    ├── context/
    ├── hooks/
    ├── pages/
    ├── services/
    ├── styles/
    ├── test/
    └── utils.js
```

### Important directories

| Directory | Responsibility |
|---|---|
| `components/` | Reusable UI components |
| `context/` | Theme and toast notification state |
| `hooks/` | Custom React hooks |
| `pages/` | Application pages |
| `services/` | Backend API communication |
| `styles/` | Application styling |
| `test/` | Frontend tests |

---

## 6. Technology Stack

| Technology | Purpose |
|---|---|
| React 19 | User interface |
| React Router 7 | Client-side navigation |
| Bootstrap 5 | Responsive layout and UI |
| Axios | HTTP requests to the backend |
| React Hook Form | Form handling |
| Recharts | Dashboard charts |
| Webpack 5 | Bundling and development server |
| Babel | JavaScript and JSX compilation |
| Jest | Frontend testing |

### Why Webpack instead of Vite?

The earlier Vite/Rolldown toolchain included native binary dependencies that were blocked by Windows Smart App Control.

Webpack and Babel were introduced as an alternative build setup.

The frontend application components, pages, services, hooks, contexts, and styling were retained while the build and testing configuration was changed.

---

## 7. Native Dependency Audit

The project includes a custom native dependency audit script.

It checks:

- Package declarations.
- The npm lockfile.
- Installed `node_modules` files.
- Platform-specific dependencies.
- Known native package names.
- Potential executable binaries.

Run the audit after installing dependencies or changing packages:

```bash
npm run audit:native
```

The audit is a precautionary tool. It cannot guarantee that Windows Smart App Control will allow every dependency.

It also cannot detect every possible native binary or predict Microsoft's reputation-based security decisions.

WebAssembly files may be reported as informational items.

Do not disable Windows security protections to bypass a blocked dependency.

---

## 8. Troubleshooting

| Problem | Suggested solution |
|---|---|
| `npm install` fails | Review the complete error output and run the native dependency audit. |
| Smart App Control blocks a file | Check the blocked file path and audit output. Do not disable security protection. |
| PowerShell blocks npm scripts | Try running the commands in Command Prompt. |
| Port `5173` is already in use | Check the process using the port before restarting the development server. |
| Cannot reach the EventFlow API | Make sure the Spring Boot backend is running on port `8081`. |
| CORS error | Open the frontend using `localhost:5173` or `localhost:4173`. |
| Page fails after refreshing a route | Make sure the Webpack or production server's SPA fallback is configured correctly. |
| Tests fail | Run `npm test` and inspect the reported test failure. |

To check the backend health endpoint, open:

`http://localhost:8081/api/health`

---

## 9. Important Notes

- Do not commit `node_modules/` or generated `dist/` files.
- Keep `package-lock.json` in version control.
- Do not commit passwords, API keys, or private environment files.
- Keep the frontend API URL consistent with the backend port.
- Run the native dependency audit after dependency changes.
- Start PostgreSQL and the backend before testing frontend API functionality.

---

**EventFlow Frontend**

Part of the EventFlow Event Management System built using React and Spring Boot.