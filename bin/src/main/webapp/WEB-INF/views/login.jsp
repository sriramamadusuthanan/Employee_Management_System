<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Log in · Employee Management</title>
<link rel="stylesheet" href="${ctx}/css/style.css">
</head>
<body>
<div class="login-wrap">
  <div class="login-card">
    <h1>Employee Management</h1>
    <p class="sub">Please log in to continue</p>
    <c:if test="${not empty error}">
      <div class="alert alert-error"><c:out value="${error}"/></div>
    </c:if>
    <form class="stack" action="${ctx}/login" method="post">
      <label for="username">Username</label>
      <input type="text" id="username" name="username" value="<c:out value='${username}'/>" required autofocus autocomplete="username">
      <label for="password">Password</label>
      <input type="password" id="password" name="password" required autocomplete="current-password">
      <button type="submit" class="btn">Log in</button>
    </form>
  </div>
</div>
</body>
</html>
