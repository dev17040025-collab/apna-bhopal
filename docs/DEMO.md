# Project demonstration (3–5 minutes)

Record the screen with **Cmd + Shift + 5 → Record Entire Screen** (Mac) and upload the video to YouTube (Unlisted) or Google Drive (anyone with the link). Put the link in the README.

Before recording: start MySQL, notification-service, apna-bhopal, review-service and `npm run dev` in `apna-bhopal-web`; have one LIVE business, one PENDING business and an admin email ready.

| Time | Show | Say |
|---|---|---|
| 0:00 | README architecture section | "Apna Bhopal: 3 Spring Boot microservices + React. Business, Review and Notification services, each with its own job and database." |
| 0:30 | Home page → search by area/category → business detail | "Customers search approved local businesses, see photos, call or WhatsApp, and read reviews." |
| 1:00 | Login → email → OTP from Gmail → logged in | "Passwordless login: 6-digit OTP sent by email through the notification service; we store only a BCrypt hash." |
| 1:30 | Owner: add business (3 steps) + photo upload → status Pending | "Owners add listings; every new or edited listing waits for admin approval." |
| 2:00 | Admin panel: approve with Verify / Feature; reject shows reason modal | "Admins moderate listings, manage categories, banners, admins and contact messages." |
| 2:30 | Customer writes a review → average rating updates | "Reviews live in the review service, which first asks the business service if the business is LIVE." |
| 3:00 | Swagger UI on 8081 → Authorize → call an API | "Every service documents its API with Swagger; protected APIs use the JWT." |
| 3:30 | GitHub: pull request with 4/4 green checks, Actions tab | "Every pull request runs 64 automated tests in GitHub Actions before we merge." |
| 4:00 | `docker compose up` (optional) | "The whole system starts with one command using Docker Compose." |
