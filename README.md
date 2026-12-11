# Employee Management System

A web application for managing employees, departments, attendance and leave requests, with role-based access.
Built with **Java Servlets, JSP (JSTL), Hibernate 5 and MySQL**, packaged with Maven and run on Apache Tomcat 10.

> Screenshots: add images to a `docs/` folder and link them here, for example
> `![Dashboard](docs/dashboard.png)`.

## Features

**Accounts and security**
- Login and logout with BCrypt-hashed passwords
- Three roles: **ADMIN**, **HR**, **EMPLOYEE**
- New session on login (prevents session fixation), CSRF token on every form
- Temporary lockout after 5 failed logins (10 minutes)
- Private pages are not cached, so the Back button does not show them after logout
- Change password from the Profile page

**Employees** (ADMIN, HR)
- Add, edit, view and delete (soft delete: the row is kept, the person can no longer log in)
- Search by name, email or phone, filter by department, pagination
- Optional address and optional login account created together with the employee
- Validation: required fields, email format, unique email and phone, salary range

**Departments**
- ADMIN: add, rename, delete (blocked while employees belong to it)
- HR: view only

**Attendance**
- Employees check in and out once per day and see their last 31 records
- ADMIN and HR see everyone's attendance for any chosen day

**Leave**
- Employees apply with dates and a reason (no past dates, overlap check, max 90 days)
- ADMIN and HR approve or reject; nobody can decide their own request

**Dashboard**
- Counts of employees, departments, today's check-ins and pending leave
- Employees per department

## Tech stack

| Part | Technology |
|---|---|
| Language | Java 11+ |
| Web | Jakarta Servlet 5, JSP, JSTL 2.0 |
| Persistence | Hibernate 5.6 (JPA annotations) |
| Database | MySQL 8 |
| Passwords | jBCrypt |
| Build | Maven (WAR) |
| Server | Apache Tomcat 10.x |
| Tests | JUnit 5 |

## How it works

```
Browser -> SecurityFilter -> Servlet -> Service -> DAO -> MySQL
                                |
                               JSP (the HTML page)
```

| Layer | Package / folder | Responsibility |
|---|---|---|
| Filter | `filter` | Login check, role check, CSRF check |
| Controller | `servlets` | Reads the request, calls a service, picks the JSP |
| Service | `service` | Validation and business rules |
| DAO | `DAO_layer` | Hibernate queries only |
| Entity | `entity` | Classes mapped to database tables |
| View | `src/main/webapp/WEB-INF/views` | JSP pages (not directly reachable by URL) |
| Startup | `listener` | Creates tables and first data when the app starts |

### Database tables

`employee`, `department`, `address`, `users`, `role`, `user_role`, `attendance`, `leave_request`
(created automatically by Hibernate on first start).

## Getting started

### Requirements
- JDK 11 or newer
- Maven 3.8+ (or the Maven support built into Eclipse / IntelliJ)
- MySQL 8 running locally
- Apache Tomcat **10.x** (this app uses `jakarta.servlet`; Tomcat 9 will not work)

### 1. Clone

```bash
git clone https://github.com/<your-username>/Employee_Management_System.git
cd Employee_Management_System
```

### 2. Configure the database

Default settings are in `src/main/resources/hibernate.cfg.xml`
(MySQL on `127.0.0.1:3306`, user `root`, password `root`, database `ems`, created automatically).

To avoid committing your real password, set environment variables instead of editing the file:

| Variable | Meaning |
|---|---|
| `EMS_DB_URL` | JDBC URL, for example `jdbc:mysql://127.0.0.1:3306/ems?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC` |
| `EMS_DB_USER` | Database user |
| `EMS_DB_PASSWORD` | Database password |
| `EMS_ADMIN_PASSWORD` | Password for the first admin account (optional, min 8 characters) |

### 3. Build

```bash
mvn clean package
```

This produces `target/Management.war`.

### 4. Run

- **Command line:** copy `target/Management.war` into Tomcat's `webapps/` folder and start Tomcat.
- **Eclipse:** add a Tomcat 10 server, then right-click the project and choose *Run As -> Run on Server*.

Open: `http://localhost:8080/Management/`

### 5. First login

| | |
|---|---|
| Username | `admin` |
| Password | `admin12345` (or the value of `EMS_ADMIN_PASSWORD`) |

The admin account is created only when the `users` table is empty. **Change the password on the Profile page right away.**
The first start also creates the roles (ADMIN, HR, EMPLOYEE) and four sample departments.

## Quick tour

1. Log in as `admin`.
2. Go to **Employees -> Add employee**, fill the form and set a login password.
3. Log out and log in with that employee's email and password.
4. Check in on the dashboard and apply for leave.
5. Log back in as admin and approve the request under **Leave Requests**.

## Who can do what

| Page | ADMIN | HR | EMPLOYEE |
|---|:---:|:---:|:---:|
| Dashboard, Profile | yes | yes | yes |
| Employees (add, edit, delete) | yes | yes | no |
| Departments (view) | yes | yes | no |
| Departments (add, rename, delete) | yes | no | no |
| Attendance log (everyone) | yes | yes | no |
| Leave requests (approve, reject) | yes | yes | no |
| My attendance, my leaves | if linked to an employee | if linked | yes |
| Create HR or ADMIN logins | yes | no | no |

## Project structure

```
Management/
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   ├── java/
    │   │   ├── congi/        HibernateUtil (one SessionFactory)
    │   │   ├── DAO_layer/    BaseDao, EmployeeDao, DepartmentDao, ...
    │   │   ├── entity/       Employee, Department, Address, User, Role, Attendance, LeaveRequest
    │   │   ├── filter/       SecurityFilter
    │   │   ├── listener/     AppInitListener (tables + seed data)
    │   │   ├── service/      EmployeeService, LeaveService, ...
    │   │   ├── servlets/     LoginServlet, EmployeeServlet, ...
    │   │   └── util/         helpers (Web, PasswordUtil, SessionUser, ...)
    │   ├── resources/        hibernate.cfg.xml
    │   └── webapp/
    │       ├── css/          style.css
    │       └── WEB-INF/      web.xml, views/*.jsp
    └── test/java/util/       unit tests
```

## Running the tests

```bash
mvn test
```

## Troubleshooting

| Problem | Likely cause |
|---|---|
| App does not start, error in the Tomcat console | MySQL is not running or the password is wrong; read the first `Caused by:` line |
| `404` on every page | Wrong URL (the context path is `/Management`) or the WAR did not deploy |
| Servlets or JSP not found, `javax.servlet` errors | You are using Tomcat 9; use Tomcat 10 |
| `Table ... doesn't exist` | A DDL error at startup; check the log lines above it |
| Cannot log in as admin | The `users` table already had rows, so the default admin was not created; add one in the database or drop the tables and restart |

## Notes and limitations

- The built-in Hibernate connection pool is meant for development. Use a proper pool (HikariCP or c3p0) in production.
- Login throttling is kept in memory, so it resets when the server restarts.
- Serve the app over HTTPS in production and mark the session cookie as secure.
- Employee emails are also the login username; changing an email later does not change the login name.

## Contributing

1. Fork the repository
2. Create a branch: `git checkout -b feature/my-change`
3. Commit your changes: `git commit -m "Describe the change"`
4. Push and open a pull request

## License

Add a license of your choice (for example MIT) as a `LICENSE` file.
