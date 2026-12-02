# Apna Bhopal – Test cases and results

All tests are automated and run on every pull request by GitHub Actions (`.github/workflows/ci.yml`).
**Result: all tests pass.** Pull request #2 showed 4/4 CI checks green (3 backend services + frontend).

How to run: backend `mvn test` in each service folder (or STS: Run As → JUnit Test); frontend `npm test` in `apna-bhopal-web`.
Backend tests use JUnit 5, MockMvc and Mockito with an in-memory H2 database (`test` profile); frontend tests use Vitest + React Testing Library.

## Summary

| Module | Test class | Tests |
| --- | --- | --- |
| apna-bhopal | `ApplicationTests` | 1 |
| apna-bhopal | `AuthApiTest` | 13 |
| apna-bhopal | `BusinessLifecycleApiTest` | 2 |
| apna-bhopal | `PublicApiTest` | 3 |
| apna-bhopal | `SecurityApiTest` | 4 |
| apna-bhopal | `ValidationAndDocsApiTest` | 4 |
| review-service | `ReviewApiTest` | 6 |
| notification-service | `CircuitBreakerTest` | 4 |
| notification-service | `NotificationApiTest` | 10 |
| notification-service | `EmailOtpProviderTest` | 5 |
| apna-bhopal-web | `OtpInput.test.jsx` | 3 |
| apna-bhopal-web | `RequireRole.test.jsx` | 3 |
| apna-bhopal-web | `format.test.js` | 6 |
| **Total** | | **64** |

## apna-bhopal – `ApplicationTests`

| # | Test case | Result |
| --- | --- | --- |
| 1 | Context loads | ✅ Pass |

## apna-bhopal – `AuthApiTest`

| # | Test case | Result |
| --- | --- | --- |
| 1 | Send OTP without email or mobile → 400 | ✅ Pass |
| 2 | Send OTP with bad email → 400 | ✅ Pass |
| 3 | Send OTP with wrong mobile → 400 | ✅ Pass |
| 4 | Send email OTP works and resend within 60 s is blocked | ✅ Pass |
| 5 | Send mobile OTP still works | ✅ Pass |
| 6 | Correct email OTP logs in as owner | ✅ Pass |
| 7 | Correct mobile OTP logs in | ✅ Pass |
| 8 | OTP cannot be used twice | ✅ Pass |
| 9 | Wrong OTP → 400 | ✅ Pass |
| 10 | After three wrong attempts even the right OTP is blocked | ✅ Pass |
| 11 | Expired OTP → 400 | ✅ Pass |
| 12 | Unknown email cannot use admin login | ✅ Pass |
| 13 | Configured admin email can use admin login | ✅ Pass |

## apna-bhopal – `BusinessLifecycleApiTest`

| # | Test case | Result |
| --- | --- | --- |
| 1 | Full lifecycle with admin delete | ✅ Pass |
| 2 | Owner deletes own listing but not others | ✅ Pass |

## apna-bhopal – `PublicApiTest`

| # | Test case | Result |
| --- | --- | --- |
| 1 | Bhopal has twelve areas | ✅ Pass |
| 2 | Unknown city → 404 with message | ✅ Pass |
| 3 | Categories are listed | ✅ Pass |

## apna-bhopal – `SecurityApiTest`

| # | Test case | Result |
| --- | --- | --- |
| 1 | Owner API without token → 401 | ✅ Pass |
| 2 | Customer cannot open admin API | ✅ Pass |
| 3 | Owner cannot open admin API | ✅ Pass |
| 4 | Fake token → 401 | ✅ Pass |

## apna-bhopal – `ValidationAndDocsApiTest`

| # | Test case | Result |
| --- | --- | --- |
| 1 | Empty contact form → 400 with message | ✅ Pass |
| 2 | Contact with bad email → 400 | ✅ Pass |
| 3 | Five digit OTP is rejected before any lookup | ✅ Pass |
| 4 | Open API docs are available | ✅ Pass |

## review-service – `ReviewApiTest`

| # | Test case | Result |
| --- | --- | --- |
| 1 | Reviews of unknown business give 404 | ✅ Pass |
| 2 | Writing review needs login | ✅ Pass |
| 3 | Rating seven is rejected | ✅ Pass |
| 4 | Enroll check and my list flow | ✅ Pass |
| 5 | Owner cannot review own shop | ✅ Pass |
| 6 | Internal delete needs key | ✅ Pass |

## notification-service – `CircuitBreakerTest`

| # | Test case | Result |
| --- | --- | --- |
| 1 | Opens after threshold and blocks calls | ✅ Pass |
| 2 | Success resets failures | ✅ Pass |
| 3 | Half open allows one trial then closes on success | ✅ Pass |
| 4 | Failed trial opens again | ✅ Pass |

## notification-service – `NotificationApiTest`

| # | Test case | Result |
| --- | --- | --- |
| 1 | Call without API key → 401 | ✅ Pass |
| 2 | Ping with key shows provider | ✅ Pass |
| 3 | Email OTP is accepted | ✅ Pass |
| 4 | SMS OTP is accepted | ✅ Pass |
| 5 | Bad email → 400 | ✅ Pass |
| 6 | Bad mobile → 400 | ✅ Pass |
| 7 | Unknown channel → 400 | ✅ Pass |
| 8 | Sixth OTP for same email in one hour is rate limited | ✅ Pass |
| 9 | Same email different case counts as one destination | ✅ Pass |
| 10 | Twenty first request from one IP is rate limited | ✅ Pass |

## notification-service – `EmailOtpProviderTest`

| # | Test case | Result |
| --- | --- | --- |
| 1 | Sends html email with OTP but not in subject | ✅ Pass |
| 2 | Only supports email | ✅ Pass |
| 3 | Wrong password is not retried | ✅ Pass |
| 4 | Server down is retryable | ✅ Pass |
| 5 | Missing sender address fails fast | ✅ Pass |

## apna-bhopal-web – `OtpInput.test.jsx`

| # | Test case | Result |
| --- | --- | --- |
| 1 | Shows 6 boxes and focuses the first one | ✅ Pass |
| 2 | Moves to the next box after a digit and ignores letters | ✅ Pass |
| 3 | Fills all boxes on paste and reports the complete code | ✅ Pass |

## apna-bhopal-web – `RequireRole.test.jsx`

| # | Test case | Result |
| --- | --- | --- |
| 1 | Sends a logged-out user to the owner login and remembers the page | ✅ Pass |
| 2 | Shows the page to a logged-in owner | ✅ Pass |
| 3 | Explains when a customer opens an owner page | ✅ Pass |

## apna-bhopal-web – `format.test.js`

| # | Test case | Result |
| --- | --- | --- |
| 1 | Sends an email (lower-cased) when the id looks like an email | ✅ Pass |
| 2 | Sends a mobile when the id is 10 digits | ✅ Pass |
| 3 | Accepts only Indian mobile numbers starting with 6-9 | ✅ Pass |
| 4 | Rejects emails without a proper domain | ✅ Pass |
| 5 | Falls back to the custom category, then to Other | ✅ Pass |
| 6 | Builds a WhatsApp link with the +91 prefix and encoded text | ✅ Pass |
