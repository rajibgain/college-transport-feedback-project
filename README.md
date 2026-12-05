# Techno India University, Kolkata — Transport Delay and Route Feedback System

An Advanced Java/Jakarta EE assignment project for recording TIU bus arrival performance and student route feedback. It uses Servlets, JSP, JDBC, and MySQL.

## Assignment coverage

- Maintain routes and buses: add, edit, activate, and pause records.
- Record a date, route, bus, stop, scheduled time, and actual time for each arrival.
- Accept route feedback with category and 1–5 rating without requesting student identity fields.
- Report average delay and on-time rate by route.
- Flag a route as frequently delayed when it has at least 3 observations in the chosen period and at least half arrived late.
- Generate a date-filtered weekly report for up to seven consecutive days, with one-click **Download PDF** export.
- Starts with a clean, blank database schema (`database/schema.sql`) ready for real student feedback and five-day bus observations (retain the field log in `docs/observation-log-template.csv`).

## Requirements

- JDK 17 or later
- Apache Maven 3.9 or later
- MySQL 8.0 or later
- Apache Tomcat 10.1 (Jakarta Servlet 6.0)

## Setup and run

1. Create the empty database and tables:

   ```sql
   SOURCE database/schema.sql;
   ```

   Run it from the MySQL command line while the current directory is this project, or open and execute the script in MySQL Workbench.

2. Create a dedicated MySQL account for the app. Run this as a MySQL administrator after loading the schema:

   ```sql
   CREATE USER 'transport_app'@'127.0.0.1' IDENTIFIED BY 'choose-a-local-password';
   GRANT SELECT, INSERT, UPDATE ON college_transport.* TO 'transport_app'@'127.0.0.1';
   ```

   Set the JDBC environment variables in the same terminal session that will start Tomcat:

   ```powershell
   $env:DB_URL = 'jdbc:mysql://127.0.0.1:3306/college_transport?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata'
   $env:DB_USER = 'transport_app'
   $env:DB_PASSWORD = 'the-password-you-chose'
   ```

   `DB_URL` defaults to the local MySQL address on port 3306. `DB_USER` and `DB_PASSWORD` are required; the app does not fall back to the MySQL root account. Keep the password private and do not commit it to the project. Environment variables set this way last only for that terminal session.

3. Build the WAR:

   ```powershell
   mvn clean verify
   ```

4. Copy `target/transport-feedback.war` to Tomcat 10.1's `webapps` directory and start Tomcat from the same session where the database variables were set. Open `http://localhost:8080/transport-feedback/`.

   On Windows, open PowerShell and run `cd "C:\path\to\apache-tomcat-10.1\bin"`, then `.\catalina.bat run`. Press Ctrl+C in that terminal to stop it.

## Demonstration path

1. Open **Buses & routes** and add or update routes and assigned buses, then show pause/activate.
2. Open **Observations** and show the scheduled-versus-actual log across five or more collection days.
3. Open **Student feedback** and explain that the feedback table has no name, email, or phone fields.
4. Open **Overview** and review the route reliability summary.
5. Open **Weekly report**, select the five-day range, click **Update report** to highlight frequently delayed routes, and click **Download PDF** to export the formatted report.
6. Show the completed field log (`docs/observation-log-template.csv`) alongside the live database records.

## Project layout

```text
database/schema.sql                 MySQL tables, indexes, and constraints (blank starter schema)
docs/PROJECT_DOCUMENTATION.md       Report-ready design and implementation notes
docs/VIVA.md                        Viva preparation questions and concise answers
docs/observation-log-template.csv   Field sheet for five or more actual collection days
src/main/java/...                   Servlets, JDBC DAO, and JavaBeans
src/main/webapp/WEB-INF/views       JSP pages (kept behind WEB-INF)
src/main/webapp/assets/app.css      Responsive user interface styling
```

## Metric definitions

- `delay = actual arrival − scheduled arrival`, in whole minutes.
- Late arrival means actual time is later than scheduled time. An on-time or early arrival is not late.
- Average delay is the mean of `max(delay, 0)`, so early arrivals contribute zero minutes instead of reducing the delay average.
- On-time rate is the share of observations that arrived at or before the scheduled time.
- Frequently delayed means at least 3 observations and a late-arrival share of at least 50% for the selected period.

This is a classroom demonstration app. It does not include user login, staff-role access control, CSRF protection, or feedback rate limits. Keep it on your own computer for the assignment; do not expose it to the public internet or enter sensitive student information. Tomcat may keep technical request logs even though feedback records do not ask for identity fields.

## Final submission checklist

- Add your real TIU routes, buses, 5+ days of arrival observations, and student feedback in the app.
- Fill and submit `docs/observation-log-template.csv` with your 5+ actual service-day observations.
- Add your name, roll number, and screenshots to `docs/PROJECT_DOCUMENTATION.md`.
- Submit the project source, documentation, completed field log, and exported weekly PDF report.
- Review `docs/VIVA.md` and practice explaining the SQL delay formula, the 3-observation/50% threshold, OpenPDF report export, and the no-login limitation in your own words.

## Troubleshooting

- If the app shows a system message about the database, check that MySQL is running, `database/schema.sql` was loaded, and DB_URL/DB_USER/DB_PASSWORD were set in the same terminal session that started Tomcat.
- If `/transport-feedback/` returns 404, confirm Tomcat has `transport-feedback.war` in its `webapps` folder and that it is Tomcat 10.1.
- If Tomcat cannot bind to port 8080, another service may be using that port. Stop that service or choose another Tomcat connector port, then use the matching URL.
