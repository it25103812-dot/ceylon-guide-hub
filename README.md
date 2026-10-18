# Ceylon Guide Hub

A Sri Lankan tour-guide marketplace built with **Spring Boot 3.3, Thymeleaf, Spring Security, Spring Data JPA, Flyway and MySQL 8**.
Travellers search and book guides and leave reviews; guides manage their profile and booking requests; admins manage everything.

## Features

| Area | What is implemented |
|---|---|
| Authentication | Registration (traveller or guide), form login (BCrypt), logout, CSRF protection |
| Authorization | Roles `ADMIN`, `GUIDE`, `TOURIST`; URL rules in `SecurityConfig`, ownership checks in services |
| Guide search | Keyword, region, language, specialty, max hourly rate, min rating, verified-only, sorting, pagination |
| Bookings | Request (price = hourly rate x hours), guide confirm / reject / complete, traveller cancel, double-booking guard on confirmed dates, admin override |
| Reviews | Traveller creates / edits / deletes a review for a **completed** booking (one per booking); guide rating is recomputed automatically; admin moderation |
| Admin | Dashboard statistics, CRUD for users, guides (edit, verify, hide, delete), bookings (status, delete), reviews (delete) |
| Errors | `GlobalExceptionHandler` + `error.html` (400/403/404/500), validation messages on all forms |
| Database | Flyway migrations (`V1` schema, `V2` indexes) plus dev-only sample data (`db/dev/V1000`) |

## Requirements

* JDK 17 or newer (JDK 21 works)
* Maven 3.9+ (or the Maven bundled with IntelliJ IDEA / Eclipse / VS Code Java extensions)
* MySQL 8.x
* Internet access the first time, so Maven can download dependencies

> A Maven wrapper is not included. If you want one: `mvn -N wrapper:wrapper`.

## 1. Extract

Unzip `Ceylon_Guide_Hub_Spring_Boot.zip`. You get a folder `Ceylon_Guide_Hub/` containing `pom.xml`.

## 2. Create the MySQL database and user

Start MySQL (for example `sudo systemctl start mysql`, or start the MySQL service on Windows / macOS), then:

```sql
mysql -u root -p

CREATE DATABASE IF NOT EXISTS ceylon_guide_hub CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER IF NOT EXISTS 'ceylon_user'@'localhost' IDENTIFIED BY 'choose-a-strong-password';
GRANT ALL PRIVILEGES ON ceylon_guide_hub.* TO 'ceylon_user'@'localhost';
FLUSH PRIVILEGES;
```

Tables are created by Flyway on first start; you do not run any SQL scripts by hand.

## 3. Configure

```bash
cp .env.example .env        # Windows: copy .env.example .env
```

Edit `.env` and set `DB_USERNAME` and `DB_PASSWORD` to the user from step 2. `.env` is git-ignored.
Defaults if `.env` is missing: `jdbc:mysql://localhost:3306/ceylon_guide_hub`, user `root`, empty password.

## 4. Run

**Command line** (from the folder containing `pom.xml`):

```bash
mvn spring-boot:run
```

**IntelliJ IDEA**

1. *File > Open* and select `pom.xml` (choose *Open as Project*); wait for Maven import.
2. *File > Project Structure > Project SDK*: select JDK 17+.
3. Open `src/main/java/com/ceylonguidehub/CeylonGuideHubApplication.java` and click the green run icon.
4. Make sure the run configuration's **working directory** is the project root so `.env` is found
   (alternatively set `DB_USERNAME` / `DB_PASSWORD` under *Run > Edit Configurations > Environment variables*).

Open <http://localhost:8080>.

## Sample logins (development only, fake data)

Loaded only by the `dev` profile (the default). Never use these in production.

| Role | Email | Password |
|---|---|---|
| Admin | `admin@ceylonguidehub.test` | `Admin@12345` |
| Guide | `nimal@ceylonguidehub.test` (Sigiriya), `kamala@ceylonguidehub.test` (Ella), `ruwan@ceylonguidehub.test` (Mirissa, unverified) | `Password@123` |
| Traveller | `emma@example.test`, `liam@example.test` | `Password@123` |

Sample data also includes bookings in each status and two reviews.

### Profiles

* `dev` (default): `db/migration` + `db/dev` (sample data).
* `prod`: schema only. Start with `SPRING_PROFILES_ACTIVE=prod` and create your first admin yourself (insert a row into `users` with a BCrypt hash and role `ADMIN`).
  **Use a separate database for prod.** Switching a database that already ran `V1000` to `prod` makes Flyway fail validation because an applied migration is missing locally.

## Tests

```bash
mvn clean test
```

* Unit tests (Mockito): `BookingServiceTest`, `ReviewServiceTest`, `GuideServiceTest`, `UserServiceTest`
* Integration tests (`@SpringBootTest` / `@DataJpaTest`, in-memory H2, profile `test`): `SecurityIT`, `BookingFlowIT`, `GuideRepositoryIT`

The integration tests use H2 with Hibernate creating the schema and Flyway disabled, so they do **not** exercise the Flyway SQL against MySQL.

## Project layout

```
src/main/java/com/ceylonguidehub
  config/      SecurityConfig, CustomUserDetailsService, GlobalModelAttributes
  controller/  Home, Auth, Guide, Booking, Review, GuideDashboard, Admin
  dto/         Forms, search criteria, dashboard stats
  entity/      User, GuideProfile, Booking, Review, enums
  exception/   ResourceNotFound, BusinessRule, GlobalExceptionHandler
  repository/  Spring Data repositories (incl. guide search query)
  service/     UserService, GuideService, BookingService, ReviewService, AdminService
src/main/resources
  db/migration (Flyway V1, V2)   db/dev (sample data)
  templates/   Thymeleaf pages and fragments
  static/      css, js, images
src/test       unit + integration tests
```

## Troubleshooting

* `Access denied for user` - re-check `.env` credentials and the `GRANT` in step 2.
* `Unable to load authentication plugin` / `Public Key Retrieval` - the default URL already sets `allowPublicKeyRetrieval=true`.
* Port 8080 busy - set `SERVER_PORT=8081` in `.env`.
* Flyway checksum errors after editing a migration - drop and recreate the dev database (`DROP DATABASE ceylon_guide_hub;`) and start again.

## Known limitations

* Prices are shown in USD; there is no payment integration.
* No email notifications, password reset or image upload.
* Guide profiles are created for new GUIDE accounts with placeholder text; guides should complete them (admins can also edit).
