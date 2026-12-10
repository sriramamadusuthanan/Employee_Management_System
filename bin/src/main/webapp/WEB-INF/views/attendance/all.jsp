<%@ include file="/WEB-INF/views/layout/header.jspf" %>
<div class="page-head"><h1>Attendance Log</h1></div>

<form class="toolbar" action="${ctx}/attendance/all" method="get">
  <input type="date" name="date" value="<c:out value='${date}'/>" style="max-width:200px">
  <button class="btn" type="submit">Show</button>
</form>

<div class="table-wrap">
  <table>
    <thead><tr><th>Employee</th><th>Email</th><th>Check in</th><th>Check out</th></tr></thead>
    <tbody>
      <c:forEach var="a" items="${records}">
        <tr>
          <td><c:out value="${a.employee.fullName}"/></td>
          <td><c:out value="${a.employee.email}"/></td>
          <td><c:out value="${fn:substring(a.checkIn, 0, 5)}"/></td>
          <td><c:out value="${empty a.checkOut ? '-' : fn:substring(a.checkOut, 0, 5)}"/></td>
        </tr>
      </c:forEach>
      <c:if test="${empty records}"><tr><td colspan="4" class="empty">No attendance recorded for this day.</td></tr></c:if>
    </tbody>
  </table>
</div>
<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
