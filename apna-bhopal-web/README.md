# Apna Bhopal – Web (React frontend)

Modern frontend for the Apna Bhopal business directory.
**Stack:** React 19 · Vite · JavaScript (JSX) · Tailwind CSS v4 · React Router · TanStack Query · Axios

It is a separate app that talks to the Spring Boot services over REST:

| Service | Port | Used for |
|---|---|---|
| `apna-bhopal` | 8081 | Auth (OTP), businesses, categories, banners, owner + admin APIs, `/uploads` photos |
| `review-service` | 8082 | Reviews (`/api/public/{city}/businesses/{slug}/reviews`, `/api/user/**`) |
| `notification-service` | 8083 | Sends OTP emails (called by apna-bhopal, not by the browser) |

In development, the Vite dev server **proxies** `/api` and `/uploads` to these ports (see `vite.config.js`),
so the browser only sees `http://localhost:5173` and no CORS setup is needed.

## Run (VS Code)

Requirements: Node.js 20+ and the 3 Spring Boot services running.

```bash
cd apna-bhopal-web
npm install        # first time only
npm run dev        # opens http://localhost:5173
```

Other scripts:

```bash
npm run build      # production build into dist/
npm run preview    # serve the dist/ build locally
```

Different backend ports? Copy `.env.example` to `.env` and change `VITE_MAIN_API` / `VITE_REVIEW_API`.

## Folder structure (feature-based)

```
src/
  main.jsx                 React root: QueryClient, Router, Toaster
  App.jsx                  All routes + route guards
  index.css                Tailwind v4 import + brand theme tokens
  lib/
    api.js                 Axios instance: JWT Bearer header, 401 -> logout, errorMessage()
    config.js              City, site contact info, limits
    format.js  image.js  cn.js
  components/
    ui/                    Button, Field/TextInput/Select/TextArea, Badge/StatusBadge, Modal/ConfirmDialog,
                           Skeleton loaders, Empty/Error states, Pagination, Card, toast
    layout/                Navbar, Footer, Logo, PublicLayout
  features/
    auth/                  authStore (JWT in localStorage), authApi, LoginPage, OtpInput, RequireRole, useCountdown
    directory/             Home (hero search, banners, categories, featured/latest), Businesses list + filters,
                           Business detail (gallery, call/WhatsApp/maps), Categories, Contact, About, 404
    reviews/               Reviews section (summary, list, write/edit), My Reviews, star components
    owner/                 Owner dashboard, 3-step Add/Edit business form, photo upload with preview
    admin/                 Admin layout (sidebar) + Moderation, Categories, Banners, Admins, Messages tabs
```

## Pages

| URL | Who | What |
|---|---|---|
| `/` | everyone | Hero search (area · category · keyword), banners carousel, categories, featured + latest |
| `/businesses?q=&category=&areaId=&page=` | everyone | Paginated, filterable listing |
| `/b/:slug` | everyone | Business detail, photo gallery, reviews (write after login) |
| `/categories`, `/contact`, `/about` | everyone | |
| `/login?role=CLIENT\|OWNER\|ADMIN&next=` | everyone | Email (or mobile) → 6-box OTP with paste support and 60s resend timer |
| `/my-reviews` | logged in | Reviews I wrote |
| `/owner`, `/owner/new`, `/owner/edit/:id?step=1-3` | OWNER | My listings with status badges, multi-step form, photos (max 5) |
| `/admin/moderation\|categories\|banners\|admins\|messages` | ADMIN | Admin panel |

Business status values come from the backend: `PENDING`, `LIVE` (shown as "Approved · Live"), `REJECTED`.
