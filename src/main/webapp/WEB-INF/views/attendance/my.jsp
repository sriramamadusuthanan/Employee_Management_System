<%@ include file="/WEB-INF/views/layout/header.jspf" %>
<div class="page-head"><h1>My Attendance</h1></div>

<div class="card">
  <h2>Today</h2>
  <c:choose>
    <c:when test="${empty todayRecord}">
      <p>You have not checked in yet.</p>
      <form action="${ctx}/attendance/checkin" method="post"><%@ include file="/WEB-INF/views/layout/csrf.jspf" %><button class="btn" type="submit">Check in</button></form>
    </c:when>
    <c:when test="${empty todayRecord.checkOut}">
      <p>Checked in at <strong><c:out value="${fn:substring(todayRecord.checkIn, 0, 5)}"/></strong>.</p>
      <form action="${ctx}/attendance/checkout" method="post"><%@ include file="/WEB-INF/views/layout/csrf.jspf" %><button class="btn" type="submit">Check out</button></form>
    </c:when>
    <c:otherwise>
      <p>In <strong><c:out value="${fn:substring(todayRecord.checkIn, 0, 5)}"/></strong>, out <strong><c:out value="${fn:substring(todayRecord.checkOut, 0, 5)}"/></strong>. Done for today.</p>
    </c:otherwise>
  </c:choose>
</div>

<h2>Last 31 records</h2>
<div class="table-wrap">
  <table>
    <thead><tr><th>Date</th><th>Check in</th><th>Check out</th></tr></thead>
    <tbody>
      <c:forEach var="a" items="${history}">
        <tr>
          <td><c:out value="${a.workDate}"/></td>
          <td><c:out value="${fn:substring(a.checkIn, 0, 5)}"/></td>
          <td><c:out value="${empty a.checkOut ? '-' : fn:substring(a.checkOut, 0, 5)}"/></td>
        </tr>
      </c:forEach>
      <c:if test="${empty history}"><tr><td colspan="3" class="empty">No attendance records yet.</td></tr></c:if>
    </tbody>
  </table>
</div>
<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
