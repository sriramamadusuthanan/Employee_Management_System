<%@ include file="/WEB-INF/views/layout/header.jspf" %>
<div class="page-head"><h1>Leave Requests</h1></div>

<form class="toolbar" action="${ctx}/leaves/manage" method="get">
  <select name="status" onchange="this.form.submit()">
    <option value="">All</option>
    <option value="PENDING" ${status == 'PENDING' ? 'selected' : ''}>Pending</option>
    <option value="APPROVED" ${status == 'APPROVED' ? 'selected' : ''}>Approved</option>
    <option value="REJECTED" ${status == 'REJECTED' ? 'selected' : ''}>Rejected</option>
  </select>
  <noscript><button class="btn" type="submit">Filter</button></noscript>
</form>

<div class="table-wrap">
  <table>
    <thead><tr><th>Employee</th><th>From</th><th>To</th><th>Reason</th><th>Status</th><th>Actions</th></tr></thead>
    <tbody>
      <c:forEach var="l" items="${requests}">
        <tr>
          <td><c:out value="${l.employee.fullName}"/></td>
          <td><c:out value="${l.startDate}"/></td>
          <td><c:out value="${l.endDate}"/></td>
          <td><c:out value="${l.reason}"/></td>
          <td><span class="badge badge-${l.status}"><c:out value="${l.status}"/></span>
              <c:if test="${not empty l.reviewedBy}"><div class="hint">by <c:out value="${l.reviewedBy}"/></div></c:if></td>
          <td>
            <c:if test="${l.status == 'PENDING'}">
              <div class="actions">
                <form action="${ctx}/leaves/decide" method="post">
                  <%@ include file="/WEB-INF/views/layout/csrf.jspf" %>
                  <input type="hidden" name="id" value="${l.id}">
                  <input type="hidden" name="status" value="${status}">
                  <input type="hidden" name="decision" value="APPROVE">
                  <button class="btn btn-small btn-success" type="submit">Approve</button>
                </form>
                <form action="${ctx}/leaves/decide" method="post">
                  <%@ include file="/WEB-INF/views/layout/csrf.jspf" %>
                  <input type="hidden" name="id" value="${l.id}">
                  <input type="hidden" name="status" value="${status}">
                  <input type="hidden" name="decision" value="REJECT">
                  <button class="btn btn-small btn-danger" type="submit">Reject</button>
                </form>
              </div>
            </c:if>
          </td>
        </tr>
      </c:forEach>
      <c:if test="${empty requests}"><tr><td colspan="6" class="empty">No leave requests.</td></tr></c:if>
    </tbody>
  </table>
</div>
<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
