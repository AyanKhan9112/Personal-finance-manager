# Personal Finance Manager (Java)

A web application to track expenses, budgets and savings goals, built with Java Servlets, JDBC and SQLite.

## Run

Needs JDK 17 or newer and Maven (NetBeans includes Maven).

```bash
mvn compile exec:java
```

Open http://localhost:8080. The database file `finance.db` is created automatically.

To create the first administrator, set two environment variables before starting:

```bash
export PFM_ADMIN_EMAIL=admin@example.com
export PFM_ADMIN_PASSWORD='choose-a-strong-password'
mvn compile exec:java
```

Run the tests with `mvn test`.

## Features

- Registration and login with salted PBKDF2 password hashing
- Add, edit, delete, search and filter expenses
- Category budgets with warning and exceeded alerts
- Savings goals with contribution history and the amount needed per month
- Month-end spending forecast
- Reports by category and month, CSV and text download
- Admin panel: enable, disable, promote and delete users, close registration, maintenance mode, activity log

## Architecture

```
Browser -> SecurityFilter -> Servlets (web) -> Services (service) -> DAOs (dao) -> SQLite
                                  |
                              Views (view)
```

## Where each concept is used

| Concept | Where |
|---|---|
| Inheritance | `User` -> `AdminUser`, `RegularUser`; `BaseDao` -> `ExpenseDao`, `BudgetDao`, `GoalDao`; `BaseServlet` |
| Polymorphism | `User.canAccessAdmin()`, `ReportExporter` implementations |
| Interfaces | `GenericDao<T>`, `ReportExporter`, `RowMapper<T>`, `Owned` |
| Exception handling | `AppException` hierarchy, handled in `BaseServlet` |
| Collections and generics | `GenericDao<T>`, `EnumMap`, `TreeMap`, `Deque`, `BlockingQueue` |
| Multithreading | `ReportService` (thread pool, `CompletableFuture`), `AuditLogger` (producer-consumer) |
| Synchronization | `LoginLimiter`, `UserService.create` |
| JDBC | `Database` (prepared statements, transactions) and the DAO classes |
| Servlets | `com.pfm.web` |

## Security

Prepared statements, HTML escaping, CSRF tokens, session id change on login, login rate limit,
per-user data checks, and CSV formula protection. No password or admin email is stored in the code.

## Limits

Built for local use and demonstration: it listens on `127.0.0.1` over plain HTTP.
