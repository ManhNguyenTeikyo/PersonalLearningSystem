<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<!DOCTYPE html>
<html lang="ja">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>同期学習部屋</title>
<link rel="stylesheet"
      href="${pageContext.request.contextPath}/resources/css/app.css">
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/resources/css/syncRooms.css">
</head>
<body>
	<div class="mobile-container">
		<jsp:include page="includes/header.jsp" />

		<div class="page">
			<header class="page-header">
				<h2 class="page-title">同期部屋選択</h2>
				<p class="page-description">参加したい部屋を選択してください</p>
			</header>

			<!-- Morning -->
			<section class="room-section">
				<!-- 🌅 Morning -->
				<div class="room-list">
					<c:forEach var="room" items="${morningRooms}">
						<div class="room-card">
							<div class="room-header">
    							<div class="room-title-area">
        							<div class="room-time">
            							${room.startTime}～${room.endTime}
        							</div>
        							<div class="room-name">
            						${room.roomName}
        							</div>
        							<span class="badge badge-success">
            						${room.status}
        							</span>
    							</div>
							</div>
							<div class="room-info">
								<span> 👥 ${room.currentUsers}/${room.capacity} </span>
							</div>
							<div class="room-footer">
								<form action="${pageContext.request.contextPath}/joinRoom"
									method="post">
									<input type="hidden" name="roomName" value="${room.roomName}">
									<button type="submit" class="btn btn-primary join-button">
											入室</button>
								</form>
							</div>
						</div>
					</c:forEach>
				</div>
			</section>

			<!-- Afternoon -->
			<section class="room-section">
				<!-- ☀ Afternoon -->
				<div class="room-list">
					<c:forEach var="room" items="${afternoonRooms}">
						<div class="room-card">
							<div class="room-header">
    							<div class="room-title-area">
        							<div class="room-time">
            							${room.startTime}～${room.endTime}
        							</div>
        							<div class="room-name">
            						${room.roomName}
        							</div>
        							<span class="badge badge-success">
            						${room.status}
        							</span>
    							</div>
							</div>
							<div class="room-info">👥
								${room.currentUsers}/${room.capacity}</div>
							<div class="room-footer">
								<form action="${pageContext.request.contextPath}/joinRoom"
									method="post">
									<input type="hidden" name="roomName" value="${room.roomName}">
									<button class="btn btn-primary join-button">入室</button>
								</form>
							</div>
						</div>
					</c:forEach>
				</div>
			</section>

			<!-- Night -->
			<section class="room-section">
				<!-- 🌙 Night -->
				<div class="room-list">
					<c:forEach var="room" items="${nightRooms}">
						<div class="room-card">
							<div class="room-header">
    							<div class="room-title-area">
        							<div class="room-time">
            							${room.startTime}～${room.endTime}
        							</div>
        							<div class="room-name">
            						${room.roomName}
        							</div>
        							<span class="badge badge-success">
            						${room.status}
        							</span>
    							</div>
							</div>
							<div class="room-info">👥
								${room.currentUsers}/${room.capacity}</div>
							<div class="room-footer">
								<form action="${pageContext.request.contextPath}/joinRoom"
									method="post">
									<input type="hidden" name="roomName" value="${room.roomName}">
									<button class="btn btn-primary join-button">入室</button>
								</form>
							</div>
						</div>
					</c:forEach>
				</div>
			</section>

			<div class="bottom-action">
				<form action="${pageContext.request.contextPath}/logout"
					method="post">
					<button type="submit" class="btn btn-danger logout-button">
						ログアウト</button>
				</form>
			</div>

		</div>
	</div>



	<script>
const forms=document.querySelectorAll("form");
forms.forEach(form=>{
    form.addEventListener("submit",function(e){
        const button=form.querySelector("button");
        button.disabled=true;
        button.innerHTML="参加中...";
    });
});
</script>

</body>

</html>
