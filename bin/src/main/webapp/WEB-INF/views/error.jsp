<%@ page isErrorPage="true" %>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Error · Employee Management</title>
<link rel="stylesheet" href="${ctx}/css/style.css">
</head>
<body>
<div class="login-wrap">
  <div class="login-card" style="text-align:center">
    <c:set var="code" value="${requestScope['javax.servlet.error.status_code']}"/>
    <h1><c:out value="${empty code ? 'Error' : code}"/></h1>
    <p class="sub">
      <c:choose>
        <c:when test="${code == 403}">You do not have permission to open this page.</c:when>
        <c:when test="${code == 404}">The page you asked for was not found.</c:when>
        <c:otherwise>Something went wrong on our side. Please try again.</c:otherwise>
      </c:choose>
    </p>
    <a class="btn" href="${ctx}/dashboard">Back to dashboard</a>
  </div>
</div>
</body>
</html>
