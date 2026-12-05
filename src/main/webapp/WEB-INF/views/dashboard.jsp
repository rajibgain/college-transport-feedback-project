<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html><html lang="en"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>TIU Kolkata · Transport overview</title><link rel="stylesheet" href="<c:url value='/assets/app.css'/>"></head>
<body><jsp:include page="/WEB-INF/views/includes/nav.jsp"/><main class="page">
  <section class="hero"><div><p class="eyebrow">TECHNO INDIA UNIVERSITY · KOLKATA</p><h1>Route performance overview</h1><p>Track arrival reliability, record what happened at each stop, and turn student feedback into route improvements.</p></div><a class="button primary" href="<c:url value='/observations'/>">＋ Record arrival</a></section>
  <c:if test="${not empty param.saved}"><div class="notice success">Saved successfully.</div></c:if>
  <div class="stats-grid">
    <article class="stat-card"><span class="stat-label">Active routes</span><strong><c:out value="${stats.routeCount}"/></strong><span class="stat-note">Routes in service</span></article>
    <article class="stat-card"><span class="stat-label">Active buses</span><strong><c:out value="${stats.busCount}"/></strong><span class="stat-note">Vehicles assigned</span></article>
    <article class="stat-card"><span class="stat-label">Arrival observations</span><strong><c:out value="${stats.observationCount}"/></strong><span class="stat-note">Records across all dates</span></article>
    <article class="stat-card"><span class="stat-label">Average delay</span><strong><c:out value="${stats.averageDelayMinutes}"/> <small>min</small></strong><span class="stat-note"><c:out value="${stats.lateCount}"/> late arrivals recorded</span></article>
  </div>
  <section class="panel"><div class="panel-heading"><div><p class="eyebrow">THIS WEEK</p><h2>Route reliability</h2></div><span class="date-chip"><c:out value="${weekStart}"/> — <c:out value="${weekEnd}"/></span></div>
    <c:choose><c:when test="${empty weeklyRows}"><p class="empty">No arrival observations in this week yet. Add records to build the report.</p></c:when><c:otherwise><div class="table-wrap"><table><thead><tr><th>Route</th><th>Observations</th><th>Late arrivals</th><th>Average delay</th><th>On time</th><th>Flag</th></tr></thead><tbody>
      <c:forEach var="row" items="${weeklyRows}"><tr><td><strong><c:out value="${row.routeCode}"/></strong><span class="sub-cell"><c:out value="${row.routeName}"/></span></td><td><c:out value="${row.observationCount}"/></td><td><c:out value="${row.delayedCount}"/></td><td><c:out value="${row.averageDelayMinutes}"/> min</td><td><c:out value="${row.onTimeRate}"/>%</td><td><c:choose><c:when test="${row.frequentlyDelayed}"><span class="badge warning">Frequent delays</span></c:when><c:otherwise><span class="badge good">On track</span></c:otherwise></c:choose></td></tr></c:forEach>
    </tbody></table></div><p class="footnote">A route is flagged after at least 3 observations when 50% or more arrived late. Early arrivals count as zero delay in the average.</p></c:otherwise></c:choose>
  </section>
  <section class="panel"><div class="panel-heading"><div><p class="eyebrow">VOICE OF STUDENTS</p><h2>Latest route feedback</h2></div><a class="text-link" href="<c:url value='/feedback'/>">View and submit feedback →</a></div>
    <c:choose><c:when test="${empty recentFeedback}"><p class="empty">No feedback submitted yet.</p></c:when><c:otherwise><div class="feedback-list"><c:forEach var="item" items="${recentFeedback}"><article class="feedback-item"><div class="feedback-meta"><span class="badge neutral"><c:out value="${item.routeCode}"/></span><span><c:out value="${item.category}"/></span><span class="stars"><c:out value="${item.rating}"/>/5</span><time><c:out value="${item.submittedAt}"/></time></div><p><c:out value="${item.message}"/></p></article></c:forEach></div></c:otherwise></c:choose>
  </section>
</main><footer>Techno India University, Kolkata — Transport Delay and Route Feedback System · Advanced Java project</footer></body></html>
