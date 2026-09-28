<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>


<!DOCTYPE html>
<html lang="ja">


<head>


<meta charset="UTF-8">

<meta name="viewport" content="width=device-width, initial-scale=1.0">


<title>非同期部屋</title>



<link rel="stylesheet"
	href="${pageContext.request.contextPath}/resources/css/app.css">


<link rel="stylesheet"
	href="${pageContext.request.contextPath}/resources/css/studyRoom.css">


<link rel="stylesheet"
	href="${pageContext.request.contextPath}/resources/css/asyncRoom.css">


</head>



<body>



	<div class="study-room-page">



		<div class="study-background">



			<!-- Background -->

			<div class="background-overlay"></div>




			<!-- Room Information -->


			<div class="room-information">


				<div class="room-name">${roomName}</div>



				<div class="room-type">${roomType}</div>



			</div>





			<!-- Hamburger -->


			<button id="drawerButton" class="drawer-button" type="button">

				☰</button>






			<!-- Bottom Buttons -->


			<div class="bottom-buttons">


				<div class="display-buttons">



					<button id="showBotButton" class="btn btn-outline" type="button">

						🤖 Bot</button>




					<button id="showHumanButton" class="btn btn-outline" type="button">

						👤 人</button>



				</div>






				<form action="${pageContext.request.contextPath}/leaveRoom"
					method="post">


					<button type="submit" class="btn btn-danger leave-button">

						🚪退出する</button>


				</form>



			</div>




		</div>




	</div>






	<!-- Drawer Overlay -->


	<div id="drawerOverlay" class="drawer-overlay"></div>






	<!-- Member Drawer -->


	<aside id="memberDrawer" class="member-drawer">



		<div class="drawer-header">


			<h2>メンバー一覧</h2>



			<button id="closeDrawer" class="drawer-close" type="button">

				✕</button>


		</div>






		<div class="member-list">



			<div class="member-item">


				<div class="avatar">あ</div>



				<div>


					<div class="member-name">あなた</div>



					<div class="member-status studying">● 学習中</div>


				</div>


			</div>






			<div class="member-item">


				<div class="avatar">U</div>



				<div>


					<div class="member-name">User 1</div>



					<div class="member-status studying">● 学習中</div>


				</div>


			</div>





		</div>









		<!-- Status Switch -->
		<div id="statusSwitch" class="status-switch">
			<div class="switch-slider"></div>
			<button id="studyButton" class="switch-option active" type="button">
				📖 学習中</button>
			<button id="breakButton" class="switch-option" type="button">
				☕ 休憩中</button>
		</div>

	</aside>
	<script
		src="${pageContext.request.contextPath}/resources/js/studyRoom.js">
		
	</script>
</body>
</html>