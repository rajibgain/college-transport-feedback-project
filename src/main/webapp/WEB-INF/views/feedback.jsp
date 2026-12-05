<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html><html lang="en"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>TIU Kolkata · Route feedback</title><link rel="stylesheet" href="<c:url value='/assets/app.css'/>"></head>
<body><jsp:include page="/WEB-INF/views/includes/nav.jsp"/><main class="page"><section class="page-heading"><p class="eyebrow">STUDENT VOICE</p><h1>Route feedback</h1><p>Share a specific transport issue so the TIU transport team can review it with the route’s arrival records.</p></section>
  <c:if test="${not empty error}"><div class="notice error"><c:out value="${error}"/></div></c:if><c:if test="${not empty param.saved}"><div class="notice success">Thanks. Your feedback was saved without name or contact fields.</div></c:if>
  <section class="panel form-panel"><div class="panel-heading"><div><h2>Submit feedback</h2><p class="muted">This form does not request a name, email, or phone number.</p></div></div>
    <form method="post" action="<c:url value='/feedback'/>" class="form-grid">
      <label>Route<select name="routeId" required><option value="">Select route</option><c:forEach var="route" items="${routes}"><option value="<c:out value='${route.id}'/>"><c:out value="${route.code}"/> · <c:out value="${route.name}"/></option></c:forEach></select></label>
      <label>Feedback category<select name="category" required><option value="">Select category</option><option>Delay</option><option>Safety</option><option>Cleanliness</option><option>Crowding</option><option>Driver</option><option>Other</option></select></label>
      <label>Rating<select name="rating" required><option value="">Choose 1–5</option><option value="1">1 · Poor</option><option value="2">2 · Fair</option><option value="3">3 · Okay</option><option value="4">4 · Good</option><option value="5">5 · Excellent</option></select></label>
      <label class="wide">What happened?<textarea name="message" minlength="5" maxlength="1000" rows="4" placeholder="Include the date, stop, or time if it helps explain the issue." required></textarea></label>
      <div class="form-actions"><button class="button primary" type="submit">Submit feedback</button></div>
    </form>
  </section>
  <section class="panel"><div class="panel-heading"><div><p class="eyebrow">RECENT SUBMISSIONS</p><h2>Feedback log</h2></div><span class="muted">Latest 10 · no identity fields</span></div>
    <c:choose><c:when test="${empty feedbackRows}"><p class="empty">No route feedback yet.</p></c:when><c:otherwise><div class="feedback-list"><c:forEach var="item" items="${feedbackRows}"><article class="feedback-item"><div class="feedback-meta"><span class="badge neutral"><c:out value="${item.routeCode}"/></span><span><c:out value="${item.category}"/></span><span class="stars"><c:out value="${item.rating}"/>/5</span><time><c:out value="${item.submittedAt}"/></time></div><p><c:out value="${item.message}"/></p></article></c:forEach></div></c:otherwise></c:choose>
  </section>
</main><footer>Feedback records contain no name, email, or phone fields.</footer></body></html>
