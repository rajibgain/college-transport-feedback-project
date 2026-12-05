# Viva Preparation

## Short project introduction

Personalize this introduction before presenting.

"My project is the Techno India University, Kolkata — Transport Delay and Route Feedback System. It uses Jakarta Servlets and JSP with JDBC and MySQL, plus OpenPDF for weekly report export. Staff can maintain routes and buses and record scheduled versus actual arrival times. Students can submit route feedback without entering name or contact fields. The application summarizes average delay and on-time performance, flags recurring delays in a weekly report, and lets us download that report as a PDF."

## Questions and answers

### 1. What problem does your project solve?

It replaces scattered transport delay reports with a dated route-level observation log and a consistent weekly performance summary.

### 2. What is the role of a Servlet?

A Servlet receives an HTTP request, reads and validates form fields, calls the data access layer, and forwards results to a JSP or redirects after a write.

### 3. What is JSP used for here?

JSP renders the HTML pages using server-side data placed in request attributes. JSTL loops through JavaBeans and encodes submitted text when showing it.

### 4. How does JDBC connect to MySQL?

The Db helper opens a DriverManager connection using the MySQL JDBC URL and credentials. TransportDao executes prepared statements and closes resources with try-with-resources.

### 5. What does DAO mean?

DAO means Data Access Object. TransportDao keeps SQL and persistence logic out of the servlets and JSP pages.

### 6. How do you calculate delay?

The SQL query subtracts scheduled time from actual time in minutes. Late means the difference is above zero. For average delay, early and on-time arrivals count as zero rather than reducing the average.

### 7. How is a frequently delayed route identified?

It needs at least three observations in the selected period, and at least half of those observations must be late.

### 8. How do you meet the five-day observation requirement?

We collect scheduled and actual arrival times from at least five separate service days, enter them on the Observations page into MySQL, and keep the matching field log in `docs/observation-log-template.csv`.

### 9. How is the PDF report generated?

When you click **Download PDF** on the Weekly report or Overview page, `ReportServlet` (`/reports` with `format=pdf` or `/reports/pdf`) fetches the weekly route summary and period observations from `TransportDao` and uses `ReportPdfExporter` (built with OpenPDF) to stream an A4 PDF download to the browser.

### 9. Why are route and bus records paused instead of deleted?

Pausing prevents a route or bus from appearing in new-entry lists while preserving the foreign-key references needed to understand historic observations.

### 10. Why use prepared statements?

They bind values separately from SQL text, handle data types consistently, and reduce SQL injection risk for form inputs.

### 11. What does a foreign key do?

It enforces a valid relationship between records, such as a bus referencing an existing route or feedback referencing an existing route.

### 12. What does “anonymous feedback” mean in this project?

The feedback form and feedback table do not ask for or store a student name, email, or phone number. The web server can still keep technical request logs, so I describe the feedback record as having no identity fields rather than claiming the whole server keeps no metadata.

### 13. What is the difference between forward and sendRedirect?

Forward passes the same request to a JSP on the server. Redirect tells the browser to make a new request, which is useful after a successful form submission to avoid resubmitting on refresh.

### 14. What is the purpose of JSTL c:out?

It writes a value into the page while escaping HTML characters by default, which helps prevent user-entered feedback from being treated as markup.

### 15. What are current limitations?

There is no login or staff authorization, and CSRF protection/rate limiting are not included. A real production deployment needs access control, HTTPS, backups, and review by the transport office.

## Suggested 4-minute teacher demonstration

1. **0:00–0:30 — Problem and goal.** Explain that the project creates one dated record for a route delay and gives transport staff a route-level summary.
2. **0:30–1:00 — Architecture.** Point out the browser/JSP pages, the Servlets that validate requests, TransportDao/JDBC, and MySQL.
3. **1:00–1:40 — Overview.** Show the counts and explain that delay averages use `max(actual − scheduled, 0)`.
4. **1:40–2:20 — Observations.** Show the schedule and actual-time fields, the route/bus pairing, and the five-day observation log.
5. **2:20–2:50 — Feedback.** Show category/rating/comment fields and explain that the feedback table has no name, email, or phone fields. Mention technical server logs accurately if asked about privacy.
6. **2:50–3:20 — Directory.** Show bus/route editing and pause/reactivate behavior. Explain that historical rows remain available after pausing.
7. **3:20–4:00 — Report, PDF & evidence.** Select the five-day range, show any routes meeting the frequent-delay threshold, click **Download PDF** to open the generated PDF report, and show your completed CSV field log.

If there is time, show one rejected invalid input (such as a report longer than seven days) to demonstrate validation without creating a fake arrival record.

## Final manual checklist

- Collect and enter real route/bus details and arrival observations on at least five different service dates. Keep `docs/observation-log-template.csv` filled as evidence.
- Start MySQL, set DB_URL/DB_USER/DB_PASSWORD in the same terminal that starts Tomcat, then check the app URL before class.
- Bring the source ZIP, documentation, completed field log, downloaded PDF report, and screenshots of the overview, observation log, and weekly report.
- Practice explaining the SQL formula, the three-observation/50% threshold, OpenPDF report export, and the no-login limitation in your own words.
