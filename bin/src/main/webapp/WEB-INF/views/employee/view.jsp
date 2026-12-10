<%@ include file="/WEB-INF/views/layout/header.jspf" %>
<div class="page-head">
  <h1><c:out value="${employee.fullName}"/></h1>
  <div class="actions">
    <a class="btn btn-ghost" href="${ctx}/employees">Back</a>
    <a class="btn" href="${ctx}/employees/edit?id=${employee.id}">Edit</a>
  </div>
</div>
<div class="card">
  <dl class="details">
    <dt>Email</dt><dd><c:out value="${employee.email}"/></dd>
    <dt>Phone</dt><dd><c:out value="${employee.phone}"/></dd>
    <dt>Department</dt><dd><c:out value="${empty employee.department ? '-' : employee.department.name}"/></dd>
    <dt>Hire date</dt><dd><c:out value="${employee.hiredate}"/></dd>
    <dt>Salary</dt><dd><c:out value="${empty employee.salary ? '-' : employee.salary}"/></dd>
    <dt>Status</dt><dd><span class="badge badge-${employee.status}"><c:out value="${employee.status}"/></span></dd>
    <dt>Address</dt>
    <dd>
      <c:choose>
        <c:when test="${empty employee.address}">-</c:when>
        <c:otherwise>
          <c:out value="${employee.address.street}"/> <c:out value="${employee.address.city}"/>
          <c:out value="${employee.address.state}"/> <c:out value="${employee.address.zip}"/>
          <c:out value="${employee.address.country}"/>
        </c:otherwise>
      </c:choose>
    </dd>
  </dl>
</div>
<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
