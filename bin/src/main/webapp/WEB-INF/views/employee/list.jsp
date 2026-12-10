<%@ include file="/WEB-INF/views/layout/header.jspf" %>
<div class="page-head">
  <h1>Employees <span class="hint">(<c:out value="${total}"/>)</span></h1>
  <a class="btn" href="${ctx}/employees/new">+ Add employee</a>
</div>

<form class="toolbar" action="${ctx}/employees" method="get">
  <input type="search" name="q" value="<c:out value='${q}'/>" placeholder="Search name, email or phone">
  <select name="dept">
    <option value="">All departments</option>
    <c:forEach var="d" items="${departments}">
      <option value="${d.id}" ${dept == d.id ? 'selected' : ''}><c:out value="${d.name}"/></option>
    </c:forEach>
  </select>
  <button class="btn" type="submit">Search</button>
  <c:if test="${not empty q or not empty dept}"><a class="btn btn-ghost" href="${ctx}/employees">Clear</a></c:if>
</form>

<div class="table-wrap">
  <table>
    <thead>
      <tr><th>Name</th><th>Email</th><th>Phone</th><th>Department</th><th>Hired</th><th>Status</th><th>Actions</th></tr>
    </thead>
    <tbody>
      <c:forEach var="e" items="${employees}">
        <tr>
          <td><a href="${ctx}/employees/view?id=${e.id}"><c:out value="${e.fullName}"/></a></td>
          <td><c:out value="${e.email}"/></td>
          <td><c:out value="${e.phone}"/></td>
          <td><c:out value="${empty e.department ? '-' : e.department.name}"/></td>
          <td><c:out value="${e.hiredate}"/></td>
          <td><span class="badge badge-${e.status}"><c:out value="${e.status}"/></span></td>
          <td>
            <div class="actions">
              <a class="btn btn-small btn-ghost" href="${ctx}/employees/edit?id=${e.id}">Edit</a>
              <form action="${ctx}/employees/delete" method="post" onsubmit="return confirm('Delete this employee?');">
                <%@ include file="/WEB-INF/views/layout/csrf.jspf" %>
                <input type="hidden" name="id" value="${e.id}">
                <button class="btn btn-small btn-danger" type="submit">Delete</button>
              </form>
            </div>
          </td>
        </tr>
      </c:forEach>
      <c:if test="${empty employees}"><tr><td colspan="7" class="empty">No employees found.</td></tr></c:if>
    </tbody>
  </table>
</div>

<c:if test="${totalPages > 1}">
  <div class="pager">
    <span>Page <c:out value="${page}"/> of <c:out value="${totalPages}"/></span>
    <c:if test="${page > 1}">
      <c:url var="prevUrl" value="/employees"><c:param name="q" value="${q}"/><c:param name="dept" value="${dept}"/><c:param name="page" value="${page - 1}"/></c:url>
      <a href="${prevUrl}">&laquo; Prev</a>
    </c:if>
    <c:forEach var="p" begin="1" end="${totalPages}">
      <c:url var="pageUrl" value="/employees"><c:param name="q" value="${q}"/><c:param name="dept" value="${dept}"/><c:param name="page" value="${p}"/></c:url>
      <c:choose>
        <c:when test="${p == page}"><span class="current"><c:out value="${p}"/></span></c:when>
        <c:otherwise><a href="${pageUrl}"><c:out value="${p}"/></a></c:otherwise>
      </c:choose>
    </c:forEach>
    <c:if test="${page < totalPages}">
      <c:url var="nextUrl" value="/employees"><c:param name="q" value="${q}"/><c:param name="dept" value="${dept}"/><c:param name="page" value="${page + 1}"/></c:url>
      <a href="${nextUrl}">Next &raquo;</a>
    </c:if>
  </div>
</c:if>
<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
