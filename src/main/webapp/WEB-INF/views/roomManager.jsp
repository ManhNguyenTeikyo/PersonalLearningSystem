<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>

<!DOCTYPE html>
<html lang="ja">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>部屋管理</title>

<link rel="stylesheet"
	href="${pageContext.request.contextPath}/resources/css/app.css">
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/resources/css/roomManager.css">

</head>

<body>

	<div class="mobile-container">

		<div class="page">

			<!-- Header -->
			<header class="page-header">
				<h2 class="page-title">学習部屋設定</h2>
				<p class="page-description">個人学習集中支援システム</p>
			</header>

			<!-- Add Button -->
			<div class="bottom-action-between">
				<div>部屋一覧　</div>

				<form action="${pageContext.request.contextPath}/addRoom"
					method="get">

					<button class="btn btn-primary">＋ 部屋を追加</button>

				</form>
			</div>

			<!-- Room List -->
			<div class="room-list">

				<c:forEach var="room" items="${rooms}">

					<div class="card manager-room-card">

						<div class="room-header">

							<div>

								<div class="room-title">${room.roomName}</div>

								<div class="room-time">⏰ ${room.startTime} ～
									${room.endTime}</div>

							</div>

						</div>

						<div class="room-info">👥 ${room.currentUsers} /
							${room.capacity}</div>

						<div class="card-footer">

							<form action="${pageContext.request.contextPath}/editRoom"
								method="get">

								<input type="hidden" name="roomId" value="${room.id}">

								<button class="btn btn-outline btn-small">変更</button>

							</form>

							<form action="${pageContext.request.contextPath}/deleteRoom"
								method="post" onsubmit="return confirm('この部屋を削除しますか？');">

								<input type="hidden" name="roomId" value="${room.id}">

								<button class="btn btn-danger btn-small">削除</button>

							</form>

						</div>

					</div>

				</c:forEach>

				<!-- Display when there are no rooms -->
				<c:if test="${empty rooms}">
					<div class="card" style="text-align: center; padding: 40px;">
						登録されている同期部屋はありません。</div>
				</c:if>

			</div>

			<!-- Logout -->
			<div class="bottom-action">

				<form action="${pageContext.request.contextPath}/logout"
					method="post">

					<button class="btn btn-danger btn-block">ログアウト</button>

				</form>

			</div>

		</div>

	</div>

</body>
</html>