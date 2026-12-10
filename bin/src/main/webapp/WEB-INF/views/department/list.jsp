<%@ include file="/WEB-INF/views/layout/header.jspf" %>
<div class="page-head"><h1>Departments</h1></div>

<c:if test="${user.admin}">
  <form class="stack card" action="${ctx}/departments/save" method="post">
    <%@ include file="/WEB-INF/views/layout/csrf.jspf" %>
    <input type="hidden" name="id" value="${empty editing ? 0 : editing.id}">
    <h2><c:out value="${empty editing ? 'Add department' : 'Rename department'}"/></h2>
    <div style="display:flex; gap:10px; flex-wrap:wrap; align-items:center">
      <input type="text" name="name" maxlength="80" required placeholder="Department name" style="max-width:320px" value="<c:out value='${editing.name}'/>">
      <button class="btn" type="submit">Save</button>
      <c:if test="${not empty editing}"><a class="btn btn-ghost" href="${ctx}/departments">Cancel</a></c:if>
    </div>
  </form>
</c:if>

<div class="table-wrap">
  <table>
    <thead><tr><th>#</th><th>Name</th><c:if test="${user.admin}"><th>Actions</th></c:if></tr></thead>
    <tbody>
      <c:forEach var="d" items="${departments}">
        <tr>
          <td><c:out value="${d.id}"/></td>
          <td><c:out value="${d.name}"/></td>
          <c:if test="${user.admin}">
            <td>
              <div class="actions">
                <a class="btn btn-small btn-ghost" href="${ctx}/departments?edit=${d.id}">Rename</a>
                <form action="${ctx}/departments/delete" method="post" onsubmit="return confirm('Delete this department?');">
                  <%@ include file="/WEB-INF/views/layout/csrf.jspf" %>
                  <input type="hidden" name="id" value="${d.id}">
                  <button class="btn btn-small btn-danger" type="submit">Delete</button>
                </form>
              </div>
            </td>
          </c:if>
        </tr>
      </c:forEach>
      <c:if test="${empty departments}"><tr><td colspan="3" class="empty">No departments yet.</td></tr></c:if>
    </tbody>
  </table>
</div>
<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
