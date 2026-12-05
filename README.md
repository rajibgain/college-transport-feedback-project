# Techno India University, Kolkata — Transport Delay and Route Feedback System

An Advanced Java/Jakarta EE assignment project for recording TIU bus arrival performance and student route feedback. It uses Servlets, JSP, JDBC, and MySQL.

## Assignment coverage

- Maintain routes and buses: add, edit, activate, and pause records.
- Record a date, route, bus, stop, scheduled time, and actual time for each arrival.
- Accept route feedback with category and 1–5 rating without requesting student identity fields.
- Report average delay and on-time rate by route.
- Flag a route as frequently delayed when it has at least 3 observations in the chosen period and at least half arrived late.
- Generate a date-filtered weekly report for up to seven consecutive days.
- Include sample records for five consecutive dates (30 November–4 December 2026) in `database/schema.sql`.

The five-day SQL rows are **illustrative demo data**, not a claim that real bus observations were collected. The route labels and TIU-DEMO bus identifiers are fictional placeholders; replace them with official routes and fleet data from the TIU transport office. For the assignment demonstration, collect actual TIU bus observations and retain the filled field log in `docs/observation-log-template.csv`.

## Requirements

- JDK 17 or later
- Apache Maven 3.9 or later
- MySQL 8.0 or later
- Apache Tomcat 10.1 (Jakarta Servlet 6.0)

## Setup and run

1. Create the database and insert the demonstration rows:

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

1. Open **Overview** and review the five-day route comparison.
2. Open **Observations** and show the scheduled-versus-actual log. Add one observation from a real collection day.
3. Open **Student feedback** and explain that the feedback table has no name, email, or phone fields. If you submit a live test comment, use a demo database so it does not mix with real collection results.
4. Open **Buses & routes** and demonstrate updating a route or bus, then pausing/activating it.
5. Open **Weekly report** and select 30 November through 4 December 2026. R01 and R03 meet the sample frequent-delay threshold; R02 does not.
6. Explain that SQL sample rows are labeled demo data. Show the completed observation log for five actual collection days as your evidence.

For a fresh repeat, rerunning the SQL script upserts the route, bus, and observation sample rows. The example feedback is inserted once. Records users submit in the browser are retained.

## Project layout

```text
database/schema.sql                 MySQL tables, indexes, constraints, and demo data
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

- Replace fictional route and bus placeholders only with details confirmed by the TIU transport office.
- Collect actual scheduled and arrival times on at least five separate service days. Fill and submit `docs/observation-log-template.csv`; do not describe the SQL sample rows as field measurements.
- Check with your teacher how to read the brief's date `5/12/2026`. In India it commonly means 5 December 2026, but a different date format would mean May 12.
- Submit the project source, documentation, and completed field log. Take clear screenshots of the dashboard, observation log, and weekly report for your demonstration notes.
- Review the viva answers and explain the code in your own words. Be ready to describe the demo data and the app's no-login limitation.

## Troubleshooting

- If the app shows a system message about the database, check that MySQL is running, `database/schema.sql` was loaded, and DB_URL/DB_USER/DB_PASSWORD were set in the same terminal session that started Tomcat.
- If `/transport-feedback/` returns 404, confirm Tomcat has `transport-feedback.war` in its `webapps` folder and that it is Tomcat 10.1.
- If Tomcat cannot bind to port 8080, another service may be using that port. Stop that service or choose another Tomcat connector port, then use the matching URL.
