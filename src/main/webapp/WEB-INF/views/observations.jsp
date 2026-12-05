<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html><html lang="en"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>TIU Kolkata · Arrival observations</title><link rel="stylesheet" href="<c:url value='/assets/app.css'/>"></head>
<body><jsp:include page="/WEB-INF/views/includes/nav.jsp"/><main class="page"><section class="page-heading"><p class="eyebrow">FIELD DATA</p><h1>Arrival observations</h1><p>Enter the scheduled and observed arrival time for a bus at a route stop. Use a fresh record for every observation.</p></section>
  <c:if test="${not empty error}"><div class="notice error"><c:out value="${error}"/></div></c:if><c:if test="${not empty param.saved}"><div class="notice success">Observation saved.</div></c:if>
  <section class="panel form-panel"><div class="panel-heading"><div><h2>Record an arrival</h2><p class="muted">Date, stop, and both times are required.</p></div><span class="badge neutral">Five-day collection is required</span></div>
    <form method="post" action="<c:url value='/observations'/>" class="form-grid">
      <label>Observation date<input type="date" name="observationDate" max="<c:out value='${today}'/>" value="<c:out value='${today}'/>" required></label>
      <label>Bus<select name="busId" required><option value="">Select bus</option><c:forEach var="bus" items="${buses}"><option value="<c:out value='${bus.id}'/>" data-route-id="<c:out value='${bus.routeId}'/>"><c:out value="${bus.registrationNumber}"/> · <c:out value="${bus.routeName}"/></option></c:forEach></select></label>
      <label>Route<select name="routeId" required><option value="">Select route</option><c:forEach var="route" items="${routes}"><option value="<c:out value='${route.id}'/>"><c:out value="${route.code}"/> · <c:out value="${route.name}"/></option></c:forEach></select></label>
      <label>Stop name<input type="text" name="stopName" maxlength="80" placeholder="e.g., Main Gate" required></label>
      <label>Scheduled arrival<input type="time" name="scheduledTime" required></label>
      <label>Actual arrival<input type="time" name="actualTime" required></label>
      <div class="form-actions"><button class="button primary" type="submit">Save observation</button></div>
    </form>
  </section>
  <section class="panel"><div class="panel-heading"><div><p class="eyebrow">RECENT DATA</p><h2>Observation log</h2></div><span class="muted">Latest 50 records</span></div>
    <c:choose><c:when test="${empty observations}"><p class="empty">No records yet. Start logging arrivals on five separate days.</p></c:when><c:otherwise><div class="table-wrap"><table><thead><tr><th>Date</th><th>Route / stop</th><th>Bus</th><th>Scheduled</th><th>Actual</th><th>Difference</th></tr></thead><tbody><c:forEach var="item" items="${observations}"><tr><td><c:out value="${item.observationDate}"/></td><td><strong><c:out value="${item.routeCode}"/></strong><span class="sub-cell"><c:out value="${item.stopName}"/> · <c:out value="${item.routeName}"/></span></td><td><c:out value="${item.busNumber}"/></td><td><c:out value="${item.scheduledTime}"/></td><td><c:out value="${item.actualTime}"/></td><td><c:choose><c:when test="${item.delayMinutes gt 0}"><span class="delay">+<c:out value="${item.delayMinutes}"/> min</span></c:when><c:otherwise><span class="good-text"><c:out value="${item.delayMinutes}"/> min</span></c:otherwise></c:choose></td></tr></c:forEach></tbody></table></div></c:otherwise></c:choose>
  </section>
</main><footer>Log actual observations on at least five separate dates for the assignment demonstration.</footer>
<script>
  const busSelect = document.querySelector('select[name="busId"]');
  const routeSelect = document.querySelector('select[name="routeId"]');
  busSelect?.addEventListener('change', () => {
    const routeId = busSelect.selectedOptions[0]?.dataset.routeId;
    if (routeId) routeSelect.value = routeId;
  });
  routeSelect?.addEventListener('change', () => {
    const selectedBus = busSelect.selectedOptions[0];
    if (selectedBus?.value && selectedBus.dataset.routeId !== routeSelect.value) busSelect.value = '';
  });
</script>
</body></html>
