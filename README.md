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
