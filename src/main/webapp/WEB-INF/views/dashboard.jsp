<%@ include file="/WEB-INF/views/layout/header.jspf" %>
<div class="page-head">
  <h1>Welcome, <c:out value="${user.displayName}"/></h1>
  <span class="hint"><c:out value="${today}"/></span>
</div>

<c:if test="${user.manager}">
  <div class="cards">
    <div class="stat"><div class="num"><c:out value="${totalEmployees}"/></div><div class="label">Active employees</div></div>
    <div class="stat"><div class="num"><c:out value="${totalDepartments}"/></div><div class="label">Departments</div></div>
    <div class="stat"><div class="num"><c:out value="${presentToday}"/></div><div class="label">Checked in today</div></div>
    <div class="stat"><div class="num"><c:out value="${pendingLeaves}"/></div><div class="label">Pending leave requests</div></div>
  </div>

  <div class="card">
    <h2>Employees by department</h2>
    <c:choose>
      <c:when test="${empty byDepartment}"><p class="empty">No employees assigned to a department yet.</p></c:when>
      <c:otherwise>
        <div class="table-wrap">
          <table>
            <thead><tr><th>Department</th><th>Employees</th></tr></thead>
            <tbody>
              <c:forEach var="row" items="${byDepartment}">
                <tr><td><c:out value="${row[0]}"/></td><td><c:out value="${row[1]}"/></td></tr>
              </c:forEach>
            </tbody>
          </table>
        </div>
      </c:otherwise>
    </c:choose>
  </div>
</c:if>

<c:if test="${user.linkedToEmployee}">
  <div class="card">
    <h2>Today's attendance</h2>
    <c:choose>
      <c:when test="${empty todayAttendance}">
        <p>You have not checked in yet.</p>
        <form action="${ctx}/attendance/checkin" method="post"><%@ include file="/WEB-INF/views/layout/csrf.jspf" %><button class="btn" type="submit">Check in</button></form>
      </c:when>
      <c:when test="${empty todayAttendance.checkOut}">
        <p>Checked in at <strong><c:out value="${fn:substring(todayAttendance.checkIn, 0, 5)}"/></strong>.</p>
        <form action="${ctx}/attendance/checkout" method="post"><%@ include file="/WEB-INF/views/layout/csrf.jspf" %><button class="btn" type="submit">Check out</button></form>
      </c:when>
      <c:otherwise>
        <p>In <strong><c:out value="${fn:substring(todayAttendance.checkIn, 0, 5)}"/></strong>, out <strong><c:out value="${fn:substring(todayAttendance.checkOut, 0, 5)}"/></strong>. Done for today.</p>
      </c:otherwise>
    </c:choose>
  </div>
</c:if>

<c:if test="${not user.manager and not user.linkedToEmployee}">
  <div class="card"><p>Your login is not linked to an employee record.</p></div>
</c:if>
<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
