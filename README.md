# Employee Management System

Servlets + JSP (JSTL) + Hibernate 5 + MySQL, built with Maven and run on **Tomcat 10** (Jakarta Servlet 5).

## Features
- Login / logout with BCrypt passwords, session fixation protection, CSRF tokens, brute-force lockout
- Roles: **ADMIN** (everything), **HR** (employees, attendance log, leave decisions), **EMPLOYEE** (own attendance, leave, profile)
- Employees: add, edit, view, search, filter by department, pagination, soft delete, optional address and login account
- Departments: add, rename, delete (blocked while employees belong to it)
- Attendance: check in / check out, 31-day history, HR/admin daily log
- Leave: apply, overlap check, approve / reject (nobody can decide their own request)
- Dashboard with counts, profile page with change password

## Run it
1. Install MySQL 8 and Tomcat 10.x, JDK 11+.
2. Database settings are in `src/main/resources/hibernate.cfg.xml` (default: user `root`, password `root`,
   database `ems`, created automatically). To keep the password out of Git set the environment variables
   `EMS_DB_URL`, `EMS_DB_USER`, `EMS_DB_PASSWORD` instead.
3. `mvn clean package`, then deploy `target/Management.war` to Tomcat (or *Run on Server* in Eclipse).
4. Open `http://localhost:8080/Management/` and log in with **admin / admin12345**
   (set `EMS_ADMIN_PASSWORD` before the first start to choose another). Change it on the Profile page.

Tables, roles, four sample departments and the admin user are created on first start.

## Layout
```
entity/      JPA entities            DAO_layer/   Hibernate queries only
service/     validation + rules      servlets/    thin controllers
filter/      login, roles, CSRF      listener/    startup (tables + seed data)
util/        helpers                 WEB-INF/views/   JSP pages
```
