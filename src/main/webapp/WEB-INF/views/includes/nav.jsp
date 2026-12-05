<%@ page pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<header class="topbar">
  <a class="brand" href="<c:url value='/dashboard'/>"><img class="brand-logo" src="<c:url value='/assets/tiu-logo.png'/>" alt="Techno India University, West Bengal logo"><span class="brand-context">Kolkata · Transport Operations</span></a>
  <nav aria-label="Main navigation">
    <a href="<c:url value='/dashboard'/>">Overview</a>
    <a href="<c:url value='/observations'/>">Observations</a>
    <a href="<c:url value='/reports'/>">Weekly report</a>
    <a href="<c:url value='/feedback'/>">Student feedback</a>
    <a href="<c:url value='/manage'/>">Buses & routes</a>
  </nav>
</header>
