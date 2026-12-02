# Apna Bhopal – API list

Generated from the controllers. Interactive docs: Swagger UI on each service (`/swagger-ui.html`). Ready-made requests: [Postman collection](ApnaBhopal.postman_collection.json).

Auth: send `Authorization: Bearer <JWT>` (from `POST /api/auth/verify-otp`). Internal APIs need the `X-Internal-Api-Key` header. Errors always come back as `{"error": "message"}`.


## apna-bhopal (8081)

| Method | Path | Access | Controller |
| --- | --- | --- | --- |
| GET | `/api/admin/banners` | ADMIN | AdminBannerController |
| POST | `/api/admin/banners` | ADMIN | AdminBannerController |
| PUT | `/api/admin/banners/{id}` | ADMIN | AdminBannerController |
| DELETE | `/api/admin/banners/{id}` | ADMIN | AdminBannerController |
| GET | `/api/admin/businesses` | ADMIN | AdminBusinessController |
| GET | `/api/admin/businesses/{id}` | ADMIN | AdminBusinessController |
| PUT | `/api/admin/businesses/{id}/approve` | ADMIN | AdminBusinessController |
| PUT | `/api/admin/businesses/{id}/reject` | ADMIN | AdminBusinessController |
| PUT | `/api/admin/businesses/{id}/featured` | ADMIN | AdminBusinessController |
| DELETE | `/api/admin/businesses/{id}` | ADMIN | AdminBusinessController |
| PUT | `/api/admin/businesses/{id}/verified` | ADMIN | AdminBusinessController |
| GET | `/api/admin/categories` | ADMIN | AdminCategoryController |
| POST | `/api/admin/categories` | ADMIN | AdminCategoryController |
| PUT | `/api/admin/categories/{id}` | ADMIN | AdminCategoryController |
| GET | `/api/admin/messages` | ADMIN | AdminMessageController |
| DELETE | `/api/admin/messages/{id}` | ADMIN | AdminMessageController |
| GET | `/api/admin/ping` | ADMIN | AdminPingController |
| GET | `/api/admin/admins` | ADMIN | AdminUserController |
| POST | `/api/admin/admins` | ADMIN | AdminUserController |
| DELETE | `/api/admin/admins/{id}` | ADMIN | AdminUserController |
| POST | `/api/auth/send-otp` | Public | AuthController |
| GET | `/api/auth/config` | Public | AuthController |
| POST | `/api/auth/check-login` | Public | AuthController |
| POST | `/api/auth/firebase-login` | Public | AuthController |
| POST | `/api/auth/verify-otp` | Public | AuthController |
| GET | `/api/auth/me` | Logged in | AuthController |
| GET | `/api/categories` | Public | CategoryController |
| GET | `/api/cities` | Public | CityController |
| GET | `/api/cities/{slug}/areas` | Public | CityController |
| GET | `/api/public/{citySlug}/home` | Public | HomeController |
| GET | `/api/internal/businesses/{citySlug}/{slug}` | Internal (API key) | InternalBusinessController |
| POST | `/api/owner/businesses` | OWNER | OwnerBusinessController |
| GET | `/api/owner/businesses` | OWNER | OwnerBusinessController |
| GET | `/api/owner/businesses/{id}` | OWNER | OwnerBusinessController |
| PUT | `/api/owner/businesses/{id}` | OWNER | OwnerBusinessController |
| DELETE | `/api/owner/businesses/{id}` | OWNER | OwnerBusinessController |
| POST | `/api/owner/businesses/{id}/photos` | OWNER | OwnerBusinessController |
| DELETE | `/api/owner/businesses/{id}/photos/{photoId}` | OWNER | OwnerBusinessController |
| GET | `/api/owner/ping` | OWNER | OwnerPingController |
| GET | `/api/public/{citySlug}/businesses` | Public | PublicBusinessController |
| GET | `/api/public/{citySlug}/businesses/{slug}` | Public | PublicBusinessController |
| POST | `/api/public/contact` | Public | PublicContentController |
| GET | `/api/public/banners` | Public | PublicContentController |
| GET | `/sitemap.xml` | Public | SitemapController |

## review-service (8082)

| Method | Path | Access | Controller |
| --- | --- | --- | --- |
| DELETE | `/internal/reviews/business/{businessId}` | Internal (API key) | InternalReviewController |
| GET | `/api/public/{citySlug}/businesses/{slug}/reviews` | Public | ReviewController |
| POST | `/api/user/{citySlug}/businesses/{slug}/reviews` | Logged in | ReviewController |
| GET | `/api/user/{citySlug}/businesses/{slug}/reviews/mine` | Logged in | ReviewController |
| GET | `/api/user/reviews` | Logged in | ReviewController |

## notification-service (8083)

| Method | Path | Access | Controller |
| --- | --- | --- | --- |
| POST | `/internal/otp` | Internal (API key) | OtpController |
| GET | `/internal/ping` | Internal (API key) | OtpController |
