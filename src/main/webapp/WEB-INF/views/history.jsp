<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>

<!DOCTYPE html>
<html lang="ja">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>学習履歴</title>
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/resources/css/app.css">
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/resources/css/history.css">
</head>

<body>
	<div class="mobile-container">
		<jsp:include page="includes/header.jsp" />
		<div class="page">
			<section class="history-header">
				<h2>📈 学習履歴</h2>
				<p>学習時間と目標を管理できます</p>
			</section>

			<!-- ===========================
             Study Time
        ============================ -->
			<section class="history-summary">
				<div class="summary-card">
					<div class="summary-title">今週</div>
					<div class="summary-time">${weekStudyTime}</div>
				</div>
				<div class="summary-card">
					<div class="summary-title">今月</div>
					<div class="summary-time">${monthStudyTime}</div>
				</div>
				<div class="summary-card">
					<div class="summary-title">先月</div>
					<div class="summary-time">${lastMonthStudyTime}</div>
				</div>
			</section>

			<!-- ===========================
             Goal List
        ============================ -->
			<section class="goal-section">

				<div class="goal-header">
					<h3>🎯 学習目標</h3>

					<button id="toggleGoalForm" type="button"
						class="btn btn-primary btn-small">＋追加</button>
				</div>

				<table class="goal-table">

					<thead>
						<tr>
							<th>目標</th>
							<th>予定時間</th>
							<th>操作</th>
						</tr>
					</thead>

					<tbody>

						<c:forEach var="goal" items="${goalList}">
							<tr>

								<td>${goal.goalName}</td>

								<td>${goal.studyMinutes}分</td>

								<td>

									<form action="${pageContext.request.contextPath}/deleteGoal"
										method="post">

										<input type="hidden" name="goalId" value="${goal.goalId}">

										<button type="submit" class="delete-button">🗑</button>

									</form>

								</td>

							</tr>
						</c:forEach>

					</tbody>

				</table>

				<div id="goalFormContainer" class="goal-form-container">

					<form action="${pageContext.request.contextPath}/addGoal"
						method="post" class="goal-form">

						<div class="input-group">

							<label class="input-label"> 学習目標 </label> <input type="text"
								name="goalName" class="input" maxlength="50" required>

						</div>

						<div class="input-group">

							<label class="input-label"> 予定時間（分） </label> <input type="number"
								name="studyMinutes" class="input" min="1" max="1440" required>

						</div>

						<button type="submit" class="btn btn-primary">確定</button>

					</form>

				</div>

			</section>

			<!-- ===========================
             Message Area
        ============================ -->
			<c:if test="${not empty successMessage}">
				<div class="message message-success mt-20">${successMessage}</div>
			</c:if>
			<c:if test="${not empty errorMessage}">
				<div class="message message-error mt-20">${errorMessage}</div>
			</c:if>

		</div>
	</div>

	<script>
		const toggleButton = document.getElementById("toggleGoalForm");

		const formContainer = document.getElementById("goalFormContainer");

		const goalInput = document.querySelector("input[name='goalName']");

		toggleButton.addEventListener("click", function() {

			formContainer.classList.toggle("show");

			if (formContainer.classList.contains("show")) {

				toggleButton.textContent = "✕閉じる";

				goalInput.focus();

			} else {

				toggleButton.textContent = "＋追加";

			}

		});

		document.querySelector(".goal-form").addEventListener(
				"submit",
				function(e) {

					const goal = goalInput.value.trim();

					const minutes = document
							.querySelector("input[name='studyMinutes']").value;

					if (goal === "") {

						alert("学習目標を入力してください。");

						e.preventDefault();

						return;

					}

					if (minutes <= 0) {

						alert("予定時間を入力してください。");

						e.preventDefault();

					}

				});
	</script>
</body>
</html>
