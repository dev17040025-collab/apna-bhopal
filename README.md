# Apna Bhopal v2 — 3 Spring Boot microservices

```
apna-bhopal-v2/
├── apna-bhopal/            port 8081  Business service (+ Auth, website, admin)   ~ "Course Service" + "Auth Service"
├── review-service/         port 8082  Review service (own DB)                     ~ "Enrollment Service"
└── notification-service/   port 8083  OTP SMS service                              extra helper service
```

## How the services talk
```
Browser ──► apna-bhopal (8081)          listings, login (OTP + JWT), admin
Browser ──► review-service (8082)       reviews (same JWT token works here)
review-service ──► apna-bhopal          GET /api/internal/businesses/{city}/{slug}  (exists? LIVE? owner?)
apna-bhopal ──► review-service          DELETE /internal/reviews/business/{id}      (when a listing is deleted)
apna-bhopal ──► notification-service    POST /internal/sms/otp                       (send OTP SMS)
```
Internal calls carry the header `X-Internal-Api-Key`.

## Blueprint mapping
| Blueprint | Apna Bhopal | Endpoints |
|---|---|---|
| Course: add / update / delete | Business (owner + admin) | `POST /api/owner/businesses`, `PUT /api/owner/businesses/{id}`, `DELETE /api/owner/businesses/{id}`, `DELETE /api/admin/businesses/{id}` |
| Course: get all / search | Business list + search | `GET /api/public/bhopal/businesses?q=&category=&areaId=` |
| Course: get by ID | Business detail | `GET /api/public/bhopal/businesses/{slug}`, `GET /api/owner/businesses/{id}` |
| Enrollment: enroll | Write / update a review | `POST /api/user/bhopal/businesses/{slug}/reviews` (8082) |
| Enrollment: get by student | My reviews | `GET /api/user/reviews` (8082) |
| Enrollment: already enrolled? | Have I reviewed it? | `GET /api/user/bhopal/businesses/{slug}/reviews/mine` (8082) |
| Auth (optional) | OTP login + JWT, roles CLIENT / OWNER / ADMIN | `/api/auth/send-otp`, `/api/auth/verify-otp`, `/api/auth/me` |

## React frontend (`apna-bhopal-web/`)

A separate React (JavaScript/JSX) + Tailwind app (Vite) that calls the backend APIs. Run it from VS Code
after the 3 Spring Boot services are up:

```bash
cd apna-bhopal-web
npm install     # first time only
npm run dev     # http://localhost:5173
```

The Vite dev proxy sends `/api` + `/uploads` to apna-bhopal (8081) and review calls to review-service (8082).
Details, folder structure and page list: [apna-bhopal-web/README.md](apna-bhopal-web/README.md).
The old static pages (`apna-bhopal/src/main/resources/static`) still work at http://localhost:8081 until the React app fully replaces them.

## Run (STS / Eclipse)
1. File > Import > Maven > Existing Maven Projects > select `apna-bhopal-v2` > tick all 3 > Finish.
2. Start `apna-bhopal` (8081), `review-service` (8082), `notification-service` (8083).
3. Open http://localhost:8081

`app.notification.enabled=false` (default): OTP is printed in the apna-bhopal console (dev mode), notification-service is optional.

## Environment variables (production)
| Variable | Used by | Meaning |
|---|---|---|
| INTERNAL_API_KEY | apna-bhopal, review-service | shared key for internal calls (must match) |
| NOTIFICATION_API_KEY | apna-bhopal, notification-service | shared key (must match) |
| SMS_PROVIDER, FAST2SMS_API_KEY, MSG91_AUTH_KEY, MSG91_TEMPLATE_ID | notification-service | SMS provider |

## Automated tests
Right-click a project > Run As > JUnit Test (or `mvn test`). Tests use in-memory H2, MySQL is not needed.
- apna-bhopal: PublicApiTest, SecurityApiTest, AuthApiTest, BusinessLifecycleApiTest (+ contextLoads)
- review-service: ReviewApiTest (business service is mocked)
- notification-service: NotificationApiTest, CircuitBreakerTest

## First-time setup (secrets)
Passwords are not in Git. In **apna-bhopal/** and **review-service/**:
1. Copy `secrets.properties.example` to `secrets.properties` (same folder).
2. Fill in your MySQL password and a JWT secret (32+ characters, the SAME in both services).

`secrets.properties` is listed in `.gitignore`, so it is never committed.
Alternative: set environment variables `DB_PASSWORD` and `JWT_SECRET`.

## Free OTP login (email)
Login works with **email OTP (free)** or mobile OTP. OTP rules: 6 digits (SecureRandom), stored only as a BCrypt hash,
valid 5 minutes, max 3 wrong attempts, 60 seconds before a new OTP. Firebase is optional (`FIREBASE_ENABLED=true`).

notification-service (`OTP_PROVIDER`): `console` (dev, default) | `email` (free) | `fast2sms` | `msg91` (paid SMS).

Gmail setup (free, ~500 emails/day): Google Account > Security > 2-Step Verification ON > App passwords > create one.
```
OTP_PROVIDER=email
MAIL_USERNAME=yourname@gmail.com
MAIL_PASSWORD=<16-character app password>
```
Main app: `app.notification.enabled=true`; admin login by email: `ADMIN_EMAILS=you@gmail.com`.

Existing local database (only once, after this change):
```sql
USE apnabhopal;
DROP TABLE otp_token;                                 -- only temporary OTPs; recreated on start
ALTER TABLE app_user MODIFY mobile VARCHAR(10) NULL;  -- mobile is optional now
```

Test with curl:
```bash
curl -X POST localhost:8081/api/auth/send-otp -H "Content-Type: application/json" \
     -d '{"email":"you@gmail.com","role":"CLIENT"}'
curl -X POST localhost:8081/api/auth/verify-otp -H "Content-Type: application/json" \
     -d '{"email":"you@gmail.com","otp":"123456","role":"CLIENT","name":"Your Name"}'
```
