<%@ include file="/WEB-INF/views/layout/header.jspf" %>
<div class="page-head"><h1>My Profile</h1></div>

<div class="card">
  <dl class="details">
    <dt>Username</dt><dd><c:out value="${user.username}"/></dd>
    <dt>Access</dt><dd><c:forEach var="r" items="${user.roles}" varStatus="st"><c:out value="${r}"/><c:if test="${not st.last}">, </c:if></c:forEach></dd>
    <c:if test="${not empty employee}">
      <dt>Name</dt><dd><c:out value="${employee.fullName}"/></dd>
      <dt>Email</dt><dd><c:out value="${employee.email}"/></dd>
      <dt>Phone</dt><dd><c:out value="${employee.phone}"/></dd>
      <dt>Department</dt><dd><c:out value="${empty employee.department ? '-' : employee.department.name}"/></dd>
      <dt>Hire date</dt><dd><c:out value="${employee.hiredate}"/></dd>
    </c:if>
  </dl>
</div>

<form class="stack card" action="${ctx}/profile" method="post" style="max-width:480px">
  <%@ include file="/WEB-INF/views/layout/csrf.jspf" %>
  <h2>Change password</h2>
  <label for="oldPassword">Current password</label>
  <input type="password" id="oldPassword" name="oldPassword" required autocomplete="current-password">
  <label for="newPassword">New password</label>
  <input type="password" id="newPassword" name="newPassword" minlength="8" required autocomplete="new-password">
  <label for="confirmPassword">Confirm new password</label>
  <input type="password" id="confirmPassword" name="confirmPassword" minlength="8" required autocomplete="new-password">
  <div class="form-actions"><button class="btn" type="submit">Change password</button></div>
</form>
<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
