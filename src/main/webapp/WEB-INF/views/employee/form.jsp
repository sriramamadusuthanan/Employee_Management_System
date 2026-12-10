<%@ include file="/WEB-INF/views/layout/header.jspf" %>
<c:set var="isNew" value="${employeeId == 0}"/>
<div class="page-head"><h1><c:out value="${pageTitle}"/></h1></div>

<form class="stack card" action="${ctx}/employees/save" method="post">
  <%@ include file="/WEB-INF/views/layout/csrf.jspf" %>
  <input type="hidden" name="id" value="${employeeId}">

  <div class="grid">
    <div><label for="firstname">First name *</label>
      <input type="text" id="firstname" name="firstname" maxlength="50" required value="<c:out value='${form.firstname}'/>"></div>
    <div><label for="lastname">Last name *</label>
      <input type="text" id="lastname" name="lastname" maxlength="50" required value="<c:out value='${form.lastname}'/>"></div>
    <div><label for="email">Email *</label>
      <input type="email" id="email" name="email" maxlength="100" required value="<c:out value='${form.email}'/>"></div>
    <div><label for="phone">Phone *</label>
      <input type="text" id="phone" name="phone" maxlength="20" required value="<c:out value='${form.phone}'/>">
      <div class="hint">7 to 15 digits, optional leading +</div></div>
    <div><label for="hiredate">Hire date *</label>
      <input type="date" id="hiredate" name="hiredate" required value="<c:out value='${form.hiredate}'/>"></div>
    <div><label for="salary">Salary</label>
      <input type="number" id="salary" name="salary" step="0.01" min="0" value="<c:out value='${form.salary}'/>"></div>
    <div><label for="departmentId">Department</label>
      <select id="departmentId" name="departmentId">
        <option value="">-- none --</option>
        <c:forEach var="d" items="${departments}">
          <option value="${d.id}" ${form.departmentId == d.id ? 'selected' : ''}><c:out value="${d.name}"/></option>
        </c:forEach>
      </select></div>
    <div><label for="status">Status</label>
      <select id="status" name="status">
        <option value="ACTIVE" ${form.status == 'ACTIVE' ? 'selected' : ''}>ACTIVE</option>
        <option value="INACTIVE" ${form.status == 'INACTIVE' ? 'selected' : ''}>INACTIVE</option>
      </select></div>
  </div>

  <fieldset>
    <legend>Address (optional)</legend>
    <div class="grid">
      <div><label for="street">Street</label><input type="text" id="street" name="street" maxlength="150" value="<c:out value='${form.street}'/>"></div>
      <div><label for="city">City</label><input type="text" id="city" name="city" maxlength="80" value="<c:out value='${form.city}'/>"></div>
      <div><label for="state">State</label><input type="text" id="state" name="state" maxlength="80" value="<c:out value='${form.state}'/>"></div>
      <div><label for="country">Country</label><input type="text" id="country" name="country" maxlength="80" value="<c:out value='${form.country}'/>"></div>
      <div><label for="zip">ZIP / Postcode</label><input type="text" id="zip" name="zip" maxlength="15" value="<c:out value='${form.zip}'/>"></div>
    </div>
  </fieldset>

  <c:if test="${isNew}">
    <fieldset>
      <legend>Login account (optional)</legend>
      <div class="grid">
        <div><label for="loginPassword">Password</label>
          <input type="password" id="loginPassword" name="loginPassword" minlength="8" autocomplete="new-password">
          <div class="hint">Leave empty for no login. The username will be the email address.</div></div>
        <c:if test="${user.admin}">
          <div><label for="accessRole">Access level</label>
            <select id="accessRole" name="accessRole">
              <option value="EMPLOYEE" ${form.accessRole == 'EMPLOYEE' ? 'selected' : ''}>EMPLOYEE</option>
              <option value="HR" ${form.accessRole == 'HR' ? 'selected' : ''}>HR</option>
              <option value="ADMIN" ${form.accessRole == 'ADMIN' ? 'selected' : ''}>ADMIN</option>
            </select></div>
        </c:if>
      </div>
    </fieldset>
  </c:if>

  <div class="form-actions">
    <button class="btn" type="submit">Save</button>
    <a class="btn btn-ghost" href="${ctx}/employees">Cancel</a>
  </div>
</form>
<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
