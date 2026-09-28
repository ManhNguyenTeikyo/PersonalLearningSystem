<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>

<meta charset="UTF-8">

<meta name="viewport" content="width=device-width, initial-scale=1.0">

<title>Focus Together - Login</title>
<link rel="stylesheet"
      href="${pageContext.request.contextPath}/resources/css/app.css">
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/resources/css/login.css">

</head>

<body>

	<div class="mobile-container fade-in">

		<div class="page login-page">

			<div class="card login-card">

				<!-- Logo -->

				<div class="login-logo">📚</div>

				<!-- Title -->

				<div class="login-title">

					<h1>Focus Together</h1>

					<p>個人学習集中支援システム</p>

				</div>

				<!-- Error -->

				<%
				String error = (String) request.getAttribute("errorMessage");

				if (error != null) {
				%>

				<div class="message message-error">

					<%=error%>

				</div>

				<%
				}
				%>

				<!-- Login Form -->

				<form class="login-form"
					action="${pageContext.request.contextPath}/login" method="post">

					<div class="form-group">

						<label class="form-label"> ID </label> 
						<input class="input" type="text" name="userId" placeholder="ユーザーID" required>

					</div>

					<div class="form-group">

						<label class="form-label"> PASS </label> 
						<input class="input" id="password" type="password" name="password" required>

					</div>

					<button class="btn btn-primary login-button" type="submit">

						ログイン</button>

				</form>

				<div class="login-footer">Version 1.0</div>

			</div>

		</div>

	</div>

	<script src="${pageContext.request.contextPath}/resources/js/common.js"></script>

</body>

</html>