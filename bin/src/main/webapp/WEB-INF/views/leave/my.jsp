<%@ include file="/WEB-INF/views/layout/header.jspf" %>
<div class="page-head"><h1>My Leaves</h1></div>

<form class="stack card" action="${ctx}/leaves/apply" method="post">
  <%@ include file="/WEB-INF/views/layout/csrf.jspf" %>
  <h2>Apply for leave</h2>
  <div class="grid">
    <div><label for="startDate">From *</label><input type="date" id="startDate" name="startDate" required></div>
    <div><label for="endDate">To *</label><input type="date" id="endDate" name="endDate" required></div>
  </div>
  <label for="reason">Reason *</label>
  <textarea id="reason" name="reason" rows="3" maxlength="500" required></textarea>
  <div class="form-actions"><button class="btn" type="submit">Submit request</button></div>
</form>

<div class="table-wrap">
  <table>
    <thead><tr><th>From</th><th>To</th><th>Reason</th><th>Applied</th><th>Status</th><th>Reviewed by</th></tr></thead>
    <tbody>
      <c:forEach var="l" items="${leaves}">
        <tr>
          <td><c:out value="${l.startDate}"/></td>
          <td><c:out value="${l.endDate}"/></td>
          <td><c:out value="${l.reason}"/></td>
          <td><c:out value="${l.appliedOn}"/></td>
          <td><span class="badge badge-${l.status}"><c:out value="${l.status}"/></span></td>
          <td><c:out value="${empty l.reviewedBy ? '-' : l.reviewedBy}"/></td>
        </tr>
      </c:forEach>
      <c:if test="${empty leaves}"><tr><td colspan="6" class="empty">You have not applied for any leave yet.</td></tr></c:if>
    </tbody>
  </table>
</div>
<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
