# BookShop

A Spring Boot + Thymeleaf online bookstore application supporting category/book browsing, case-insensitive search, authentication with role-based access (`ADMIN` / `USER`), shopping cart management, and transactional order placement.

## Tech Stack
- Java 21, Spring Boot 3.2.4
- Spring Web MVC, Spring Data JPA, Spring Security
- Thymeleaf + Thymeleaf Layout Dialect, Bootstrap 5
- H2 (default `local` profile) / MySQL (configurable via environment variables)

## Quick Start (Local H2)

```powershell
cd web/web
.\mvnw.cmd spring-boot:run
```

On Windows/Linux/macOS, the `local` profile activates by default and uses a file-backed H2 database at `./target/book_shop` with `app.seed.enabled=true`, which idempotently seeds **8 categories** and **16 books** with cover images from Open Library.

Visit `http://localhost:8080`.

> On an empty user table, the **first registered account** at `/register` automatically receives the `ADMIN` role.

## Running with MySQL / Production

Set the database environment variables and disable the `local` profile:

```powershell
$env:SPRING_PROFILES_ACTIVE="prod"
$env:DB_URL="jdbc:mysql://localhost:3306/book_shop"
$env:DB_USERNAME="bookshop_user"
$env:DB_PASSWORD="change-me"
$env:APP_SEED_ENABLED="true" # optional: seed initial catalog
cd web/web
.\mvnw.cmd spring-boot:run
```

### Configuration Variables
| Variable | Default | Description |
| --- | --- | --- |
| `DB_URL` | `jdbc:mysql://localhost:3306/book_shop` | JDBC connection URL |
| `DB_USERNAME` | `root` | Database username |
| `DB_PASSWORD` | *(empty)* | Database password |
| `DB_DRIVER` | `com.mysql.cj.jdbc.Driver` | JDBC driver class |
| `JPA_DDL_AUTO` | `update` | Hibernate schema mode |
| `JPA_SHOW_SQL` | `false` | Log SQL statements |
| `APP_SEED_ENABLED` | `false` (`true` in `local`) | Seed starter categories and books |

## Build & Test

```powershell
cd web/web
.\mvnw.cmd test
.\mvnw.cmd package
```

Automated tests use an in-memory H2 database with seeding disabled (`app.seed.enabled=false`).

## Key Routes
- `/` -> redirects to `/category`
- `/category`, `/category/{id}`, `/category/search?query=...` — public category catalog
- `/books`, `/books/{id}`, `/books/search?query=...` — public book catalog & author/title search
- `/login`, `/register` — authentication
- `/cart`, `/cart/checkout`, `/orders`, `/orders/{id}` — authenticated shopping & order history (non-admins can only view their own orders)
- `/category/new`, `/category/{id}/edit`, `/category/{id}/delete`, `/books/{categoryId}/new`, `/books/{id}/edit`, `/books/{id}/delete` — admin management
