# Project Documentation

## Title

**Techno India University, Kolkata — Transport Delay and Route Feedback System**  
Course: Advanced Java (J2EE)  
Submission: Project demonstration, documentation, and viva

## Abstract

The system records TIU bus arrival observations and student feedback against transport routes. Staff can maintain route and bus records, then enter a date, stop, scheduled arrival, and actual arrival for each trip observation. A student can submit a route comment with a category and rating without entering a name, email, or phone number. The application calculates route average delay and on-time rate and produces a report for a selected period of up to seven days. A route is flagged as frequently delayed when at least three trips were observed and at least half were late.

The database starts blank (schema only) so that only real observations and student feedback collected for the assignment are stored. Record at least five service days of observations in the application and retain the filled field sheet in `docs/observation-log-template.csv`.

## Problem statement

Bus delays and route issues are often reported informally. Without a common record of the scheduled time, actual arrival time, date, stop, and route, the university cannot compare performance across routes or see repeated problems. This project centralizes those details and combines them with route feedback.

## Objectives

1. Store bus and route details in a relational database.
2. Record scheduled and actual arrival times for dated route stops.
3. Let students report route issues without requiring their identity.
4. Calculate route-level average delay and on-time rate.
5. Highlight routes with a recurring late-arrival pattern.
6. Generate a weekly route comparison that can be demonstrated from five or more days of collected observations.

## Scope and assumptions

- Techno India University operates the application and maintains the route directory.
- Each bus has one current assigned route. Historical observations retain the route selected when the record was entered.
- A trip observation represents a bus arriving at one named stop on one date.
- Dates and times use the TIU local time zone, Asia/Kolkata. Arrival entry is recorded to the nearest minute; the model assumes scheduled and actual time are on the same service date.
- The sample uses dates 30 November through 4 December 2026.
- Early or on-time arrival contributes zero minutes to average delay and counts as on time.
- A route is “frequently delayed” for the selected period when it has at least three observations and at least 50% of them arrived late.
- The feedback form and feedback table have no student name, email, or phone fields. Tomcat may retain technical request metadata in its server logs, so avoid promising that no technical metadata exists.
- This classroom version does not include sign-in or staff-role authorization.

## Functional requirements and implementation

| Requirement | Implementation |
|---|---|
| Maintain bus and route information | Buses & routes screens add, edit, activate, and pause route and bus records. |
| Record scheduled and actual arrival | ArrivalObservation rows store date, bus, route, stop, scheduled time, actual time, and recorded timestamp. |
| Student route feedback | Feedback form stores route, category, rating, message, and submission time without a student identity. |
| Average delay per route | Weekly SQL aggregation averages max(actual − scheduled, 0) minutes. |
| Identify frequently delayed routes | Report applies the stated minimum-count and 50% late-arrival threshold. |
| Weekly performance report | Select a start and end date up to six days apart; the report compares observations, late count, delay, and on-time rate. |
| At least five observation days | Demo SQL has sample arrival records on five separate dates. The field log template supports actual collection evidence. |

## Technology stack

- Java 17 language level
- Jakarta Servlet 6.0 and JSP on Apache Tomcat 10.1
- JDBC with MySQL Connector/J
- MySQL 8
- OpenPDF 2.0.3 (`com.github.librepdf:openpdf`) for weekly report PDF export
- HTML, CSS, JSP Expression Language, and JSTL
- Maven WAR packaging

## System architecture

The browser submits a JSP form to a Jakarta Servlet. The servlet validates values, calls the TransportDao JDBC layer, then forwards JavaBean data to a JSP or redirects after a successful write. The DAO uses prepared statements and try-with-resources to close JDBC connections, statements, and result sets. DB_URL, DB_USER, and DB_PASSWORD are read from environment variables; the user and password must be configured and the app does not default to a privileged root account.

Browser → JSP views → Jakarta Servlets → TransportDao JDBC layer → MySQL  
JavaBeans/request attributes return from the servlet to JSP for HTML rendering.

## Database design

| Table | Purpose | Main relationships |
|---|---|---|
| transport_route | Route code, name, origin, destination, and active status | Parent of bus, arrival_observation, and route_feedback |
| bus | Registration number, capacity, assigned route, and active status | References transport_route |
| arrival_observation | Date, stop, scheduled time, actual time, route, and bus | References bus and transport_route |
| route_feedback | Category, rating, comment, and submission time | References transport_route |

The uq_bus_stop_day constraint prevents duplicate records for the same bus, stop, and date. This version treats each such pair as one observation per day; representing multiple trips by the same bus at the same stop would require a trip identifier or scheduled-time key. Foreign keys preserve route and bus references. Input bounds are also enforced in the web layer.

## Delay calculation

- Raw difference = actual arrival − scheduled arrival on the same service date, in whole minutes.
- Delay minutes = max(raw difference, 0).
- Late means actual arrival is later than scheduled arrival.
- On time means actual arrival is at or before scheduled arrival.

The weekly route query groups observations by route and date range. It calculates the non-negative average delay, counts late arrivals, and calculates the percentage arriving on or before schedule. The report only evaluates routes with observations in its selected period.

## Five-day observation collection procedure

1. Select at least one representative stop on each route.
2. On five separate service dates, note the scheduled time before the bus arrives.
3. Record the actual arrival time from a clock at the stop. Use a consistent clock and time zone.
4. Enter the observation into the web form and preserve a copy in observation-log-template.csv.
5. Record unusual conditions in the field sheet notes, such as traffic, road works, weather, or a special event.
6. Submit the field sheet with the project demonstration. Keep the sample SQL data labeled as sample; do not present it as field-collected evidence.

The included sample dates are Monday 30 November to Friday 4 December 2026. Each of three demo routes has one observation on each date, for 15 sample observations total. For those sample rows, R01 has five late arrivals, R02 has two, and R03 has three. These values demonstrate the calculation only.

## Main screens

1. **Overview:** active route and bus counts, observation count, overall average delay, weekly route comparison, and recent feedback.
2. **Arrival observations:** observation entry form and recent arrival log with early/on-time/late difference.
3. **Student feedback:** category, rating, and comment submission without name/contact fields, plus recent feedback log.
4. **Buses & routes:** route and bus create/update forms, plus activate/pause controls.
5. **Weekly report:** date range filter, observation counts, late count, average delay, on-time percentage, and repeated-delay flag.

## Validation and data handling

- Required form fields are checked before database writes.
- Feedback rating is 1 through 5; comment length is 5 to 1,000 characters.
- Bus capacity is 1 through 100.
- Future observation dates are rejected.
- An actual arrival later than the current TIU-local time is rejected for today's date; both time fields must use minute precision.
- Observation bus and route must be an active assigned pair; a single SQL insert-select checks that pair at the time the observation is written.
- Paused routes and buses are removed from entry choices. Duplicate observation keys and duplicate route/bus identifiers produce a clear validation message.
- JSP output uses JSTL c:out to encode user-entered text before displaying it.
- JDBC uses prepared statements for submitted values.
- Pausing a route or bus keeps its historic observations available to report queries.
- Missing database credentials and unavailable database/schema conditions show a safe application error page instead of exposing SQL details to the user.

## Audit and verification

The project was rebuilt with `mvn clean verify`. The deployed WAR was then exercised over HTTP against temporary isolated databases; those temporary databases and grants were removed after the checks. The existing demo database was not changed.

The manual scenario audit covered:

- All application pages with seeded data, with an empty schema, with missing DB credentials, and with an unavailable database.
- Correct seeded route averages; seven-day acceptance; reversed, overlong, malformed, and maximum-calendar-date report inputs; and a report with no matching observations.
- Valid late, early, and on-time entries; duplicate, future-date, future-time, seconds-level, overlong-stop, bus/route mismatch, paused-route, and paused-bus cases.
- Feedback rating/category/length bounds, missing and paused routes, and HTML/SQL-looking text. User text remained encoded and the SQL-looking value did not change the schema.
- Route and bus create/update/pause/reactivate flows, duplicate codes/registrations, invalid capacities, malformed codes, and nonexistent IDs.
- The reporting threshold boundaries: fewer than three observations does not flag; exactly three late observations out of six meets the 50% flag threshold.

There is no JUnit suite in this project yet. The checks above were live manual HTTP scenarios, supplemented by the Maven build.

## Limitations and future improvements

- Add authenticated staff and student roles before using beyond the classroom demo.
- Add CSRF defenses, request throttling, secure transport (HTTPS), and a privacy review before any shared or public deployment.
- Add a separate scheduled-date field if overnight service times must be represented accurately.
- Add CSV export and configurable reporting periods.
- Support multiple scheduled stops and trips per bus in a normalized timetable model.
- Add charting and trend comparisons across weeks.
- Collect real observations across multiple routes and verify a feedback review process with the transport office.

## Conclusion

The application demonstrates a Java web flow from JSP forms to servlet validation, JDBC persistence, and grouped SQL reporting. The five-date sample supports a repeatable demonstration, while the field-log procedure provides a clear way to meet the assignment requirement using real transport observations. Before submission, replace demo placeholders only with transport-office-confirmed details and attach five or more actual service-day observations.
