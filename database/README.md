# Database scripts

Two MySQL 8 databases (database per service):

| Database | Owned by | Main tables |
|---|---|---|
| `apnabhopal` | apna-bhopal (8081) | `app_user`, `city`, `area`, `category`, `business`, `business_photo`, `banner`, `contact_message`, `otp_token` |
| `apnabhopal_reviews` | review-service (8082) | `review` (unique on `business_id` + `user_id`) |

| File | What it is |
|---|---|
| `schema.sql` | `CREATE DATABASE` + `CREATE TABLE` statements for both databases (structure only) |
| `seed-data.sql` | Starting data: cities, Bhopal areas, categories |

## Create the databases from the scripts
```bash
mysql -u root -p < database/schema.sql
mysql -u root -p apnabhopal < database/seed-data.sql
```
You can also skip this: the services create the databases (`createDatabaseIfNotExist=true`), the tables
(`spring.jpa.hibernate.ddl-auto=update`) and the seed data (`DataSeeder`) on first start.

## Re-export after a schema change
```bash
mysqldump -u root -p --no-data --skip-comments --databases apnabhopal apnabhopal_reviews > database/schema.sql
mysqldump -u root -p --no-create-info --skip-comments apnabhopal city area category > database/seed-data.sql
```
