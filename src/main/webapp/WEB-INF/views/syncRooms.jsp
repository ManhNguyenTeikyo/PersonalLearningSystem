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
	<jsp:include page="includes/asyncGoalModal.jsp" />
	<div class="page">
		<header class="page-header">
			<h2 class="page-title">同期部屋選択</h2>
			<p class="page-description">
				参加したい部屋を選択してください
			</p>
		</header>


		<!-- ================================= -->
		<!-- Room Duration Tabs -->
		<!-- ================================= -->
		<div class="room-tabs">
			<button type="button"
				class="room-tab active"
				data-tab="one-hour">
				1時間
			</button>
			<button type="button"
				class="room-tab"
				data-tab="thirty-minutes">
				30分
			</button>
		</div>

		<!-- ================================= -->
		<!-- 1 Hour Rooms -->
		<!-- ================================= -->

		<div id="one-hour" class="room-tab-content active">
			<h3 class="duration-title">
				1時間部屋
			</h3>
			
			
			<!-- Morning -->
			<section class="room-section">
				<h4 class="section-title">
					🌅 朝
				</h4>
				<div class="room-list">
					<c:forEach var="roomItem"
						items="${morning1HourRooms}">
						<c:set var="room" 
							value="${roomItem}"
							scope="request"/>
							
						<c:set var="currentUsers"
							value ="${currentUsersMap[room.roomId]}"
							scope="request"/>
							
						<c:set var="canJoin"
							value ="${canJoinMap[room.roomId]}"
							scope="request"/>
						<jsp:include page ="includes/roomCard.jsp"/>
					</c:forEach>
				</div>
			</section>


			<!-- Afternoon -->
			<section class="room-section">
				<h4 class="section-title">
					☀️ 昼
				</h4>
				<div class="room-list">
					<c:forEach var="roomItem"
						items="${afternoon1HourRooms}">
						<c:set var="room" 
							value="${roomItem}"
							scope="request"/>
							
						<c:set var="currentUsers"
							value ="${currentUsersMap[room.roomId]}"
							scope="request"/>
							
						<c:set var="canJoin"
							value ="${canJoinMap[room.roomId]}"
							scope="request"/>
						<jsp:include page ="includes/roomCard.jsp"/>
					</c:forEach>
				</div>
			</section>


			<!-- Night -->
			<section class="room-section">
				<h4 class="section-title">
					🌙 夜
				</h4>
				<div class="room-list">
					<c:forEach var="roomItem"
						items="${night1HourRooms}">
						<c:set var="room" 
							value="${roomItem}"
							scope="request"/>
							
						<c:set var="currentUsers"
							value ="${currentUsersMap[room.roomId]}"
							scope="request"/>
							
						<c:set var="canJoin"
							value ="${canJoinMap[room.roomId]}"
							scope="request"/>
						<jsp:include page ="includes/roomCard.jsp"/>
					</c:forEach>
				</div>
			</section>
		</div>


		<!-- ================================= -->
		<!-- 30 Minutes Rooms -->
		<!-- ================================= -->
		<div id="thirty-minutes"
			class="room-tab-content">
			<h3 class="duration-title">
				30分部屋
			</h3>


			<!-- Morning -->
			<section class="room-section">
				<h4 class="section-title">
					🌅 朝
				</h4>
				<div class="room-list">
					<c:forEach var="roomItem"
						items="${morning30MinRooms}">
						<c:set var="room" 
							value="${roomItem}"
							scope="request"/>
							
						<c:set var="currentUsers"
							value ="${currentUsersMap[room.roomId]}"
							scope="request"/>
							
						<c:set var="canJoin"
							value ="${canJoinMap[room.roomId]}"
							scope="request"/>
						<jsp:include page ="includes/roomCard.jsp"/>
					</c:forEach>
				</div>
			</section>
			
			
			<!-- Afternoon -->
			<section class="room-section">
				<h4 class="section-title">
					☀️ 昼
				</h4>
				<div class="room-list">
					<c:forEach var="roomItem"
						items="${afternoon30MinRooms}">
						<c:set var="room" 
							value="${roomItem}"
							scope="request"/>
							
						<c:set var="currentUsers"
							value ="${currentUsersMap[room.roomId]}"
							scope="request"/>
							
						<c:set var="canJoin"
							value ="${canJoinMap[room.roomId]}"
							scope="request"/>
						<jsp:include page ="includes/roomCard.jsp"/>
					</c:forEach>
				</div>
			</section>


			<!-- Night -->

			<section class="room-section">
				<h4 class="section-title">
					🌙 夜
				</h4>
				<div class="room-list">
					<c:forEach var="roomItem"
						items="${night30MinRooms}">
						<c:set var="room" 
							value="${roomItem}"
							scope="request"/>
							
						<c:set var="currentUsers"
							value ="${currentUsersMap[room.roomId]}"
							scope="request"/>
							
						<c:set var="canJoin"
							value ="${canJoinMap[room.roomId]}"
							scope="request"/>
						<jsp:include page ="includes/roomCard.jsp"/>
					</c:forEach>
				</div>
			</section>
		</div>


		<!-- ================================= -->
		<!-- Logout -->
		<!-- ================================= -->
		<div class="bottom-action">
			<form action="${pageContext.request.contextPath}/logout"
				method="post" class="logout-form">
				<button type="submit"
					class="btn btn-danger logout-button">
					ログアウト
				</button>
			</form>
		</div>
		
		
		
	</div>
</div>
<script>
/* ============================
   Room duration tabs
   ============================ */
const tabs = document.querySelectorAll(".room-tab");
const contents = document.querySelectorAll(".room-tab-content");

tabs.forEach(tab => {
	tab.addEventListener("click", function() {
		const target = this.dataset.tab;
		// Remove active
		tabs.forEach(t => {
			t.classList.remove("active");
		});
		contents.forEach(content => {
			content.classList.remove("active");
		});

		// Add active
		this.classList.add("active");
		document
			.getElementById(target)
			.classList.add("active");

	});
});

/* ============================
   Prevent double submit only on the action button
   ============================ */
const goalSelectionForm = document.getElementById("goalSelectionForm");
if (goalSelectionForm) {
	goalSelectionForm.addEventListener("submit", function() {
		const submitButton = goalSelectionForm.querySelector("button[type='submit']");
		if (submitButton && !submitButton.disabled) {
			submitButton.disabled = true;
			submitButton.textContent = "入室処理中...";
		}
	});
}

const logoutForm = document.querySelector(".logout-form");
if (logoutForm) {
	logoutForm.addEventListener("submit", function() {
		const logoutButton = logoutForm.querySelector("button[type='submit']");
		if (logoutButton && !logoutButton.disabled) {
			logoutButton.disabled = true;
			logoutButton.textContent = "ログアウト中...";
		}
	});
}

/* ============================
Automatic room status update
============================ */

function timeToMinutes(timeString) {
 if (!timeString) {
     return null;
 }
 const parts = timeString.split(":");
 const hours = parseInt(parts[0], 10);
 const minutes = parseInt(parts[1], 10);
 return hours * 60 + minutes;
}


function updateRoomStatuses() {
 const now = new Date();
 const currentMinutes = now.getHours() * 60 + now.getMinutes();
 const roomCards = document.querySelectorAll(".room-card");
 roomCards.forEach(card => {
     const startTime = card.dataset.startTime;
     console.log(startTime);
     const endTime = card.dataset.endTime;
     const capacity = parseInt(card.dataset.capacity, 10);
     const currentUsers = parseInt(card.dataset.currentUsers, 10);
     if (!startTime || !endTime) {
         return;
     }
     const startMinutes = timeToMinutes(startTime);
     const joinStartMinutes = startMinutes - 5;
     const joinEndMinutes = startMinutes + 180;    
     const status = card.querySelector(".room-status");
     const button = card.querySelector(".join-button");

     console.log(joinStartMinutes);
     console.log(currentMinutes);
     console.log(joinEndMinutes);
     /* ============================
        Full
        ============================ */
     if (currentUsers >= capacity) {
         status.textContent = "満員";
         status.className =
             "room-status badge badge-danger";
         button.disabled = true;
         button.textContent = "満員";
         button.className =
             "btn btn-secondary join-button";
         return;
     }

     /* ============================
        Joinable
        ============================ */
     if (
         currentMinutes >= joinStartMinutes &&
         currentMinutes < joinEndMinutes
     ) {
         status.textContent = "入室可能";
         status.className = "room-status badge badge-success";
         button.disabled = false;
         button.textContent = "入室";
         button.className = "btn btn-primary join-button";
         console.log("updateRoomStatuses Timing is running");	
         return;
     }


     /* ============================
        Outside join time
        ============================ */
     status.textContent = "入室時間外";
     status.className = "room-status badge badge-secondary";
     button.disabled = true;
     button.textContent = "入室できません";
     button.className = "btn btn-secondary join-button";
 });
}


/* Run immediately */
updateRoomStatuses();

/* Update every second */
setInterval(updateRoomStatuses, 1000);
</script>

<script src="${pageContext.request.contextPath}/resources/js/asyncGoalModal.js"></script>

</body>
</html>