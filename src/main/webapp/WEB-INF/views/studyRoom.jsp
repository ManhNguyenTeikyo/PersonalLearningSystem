<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<!DOCTYPE html>
<html lang="ja">
<head>
<meta charset="UTF-8">
<meta name="viewport"
    content="width=device-width, initial-scale=1.0">
<title>学習部屋</title>
<link rel="stylesheet"
    href="${pageContext.request.contextPath}/resources/css/app.css">
<link rel="stylesheet"
    href="${pageContext.request.contextPath}/resources/css/studyRoom.css">
</head>
<body>
<div class="study-room-page">
    <!-- Smartphone Frame -->
    <div class="study-background">
        <div class="background-overlay"></div>
        
	        <div id="studyRoomStage" class="study-room-stage" data-room-capacity="<c:out value='${roomCapacity}'/>">
	        	<!-- People and bots -->
	    	</div>
        
		    <!-- Top Information -->
		    <div class="room-information">
		        <div class="room-name">
		            ${roomName}
		        </div>
		        <div class="room-type">
		            ${roomType}
		        </div>
		        <div class="room-time">
		            残り
		            <span id="remainTime">
		                ${remainTime}
		            </span>
		        </div>
		    </div>

        <!-- Hamburger Button -->
        <button
            id="drawerButton"
            class="drawer-button"
            type="button">
            ☰
        </button>


        <!-- Bottom Buttons -->
        <div class="bottom-buttons">
            <div class="display-buttons">
                <!-- Keep Bot button -->
                <button
                    id="showBotButton"
                    class="btn btn-outline"
                    type="button">
                    🤖 Bot
                </button>


                <!-- Keep Human button -->
                <button
                    id="showHumanButton"
                    class="btn btn-outline"
                    type="button">
                    👤 人
                </button>
            </div>


            <!-- Leave -->
            <form
                action="${pageContext.request.contextPath}/leaveRoom"
                method="post">
                <input
                    type="hidden"
                    name="roomId"
                    value="${roomId}">
                <button
                    type="submit"
                    class="btn btn-danger leave-button">
                    🚪退出する
                </button>
            </form>
        </div>
    </div>
</div>



<!-- Drawer Overlay -->
<div
    id="drawerOverlay"
    class="drawer-overlay">
</div>


<!-- Member Drawer -->
<aside
    id="memberDrawer"
    class="member-drawer">
    <div class="drawer-header">
        <h2>
            メンバー一覧
        </h2>
        <button
            id="closeDrawer"
            class="drawer-close"
            type="button">
            ✕
        </button>
    </div>


    <!-- Member List -->
    <div class="member-list">
        <c:choose>
            <c:when test="${not empty members}">
                <c:forEach
                    var="member"
                    items="${members}">
                    <div class="member-item"
                    	data-user-id="<c:out value='${member.user.userId}'/>"
     					data-participant-type="human"
     					data-icon="👤">
                        <!-- Avatar -->
                        <div class="avatar">
                            ${member.user.userId.substring(0, 1)}
                        </div>
                        <div class="member-info">
                            <!-- User name -->
                            <div class="member-name">
                                <c:choose>
                                    <c:when test="${member.user.userId eq sessionScope.user.userId}">
                                        あなた
                                    </c:when>
                                    <c:otherwise>
                                        ${member.user.userId}
                                    </c:otherwise>
                                </c:choose>
                            </div>

                            <!-- Status -->
                            <c:choose>
                                <c:when test="${member.status eq 'BREAK'}">
                                    <div class="member-status break">
                                        ● 休憩中
                                    </div>
                                </c:when>
                                <c:otherwise>
                                    <div class="member-status studying">
                                        ● 学習中
                                    </div>
                                </c:otherwise>
                            </c:choose>
                        </div>
                    </div>
                </c:forEach>
            </c:when>
            
            <c:otherwise>
                <div class="member-item" data-empty-placeholder="true">
                    <div class="member-info">
                        <div class="member-name">
                            メンバーはいません
                        </div>
                    </div>
                </div>
            </c:otherwise>
        </c:choose>
    </div>


    <!-- Status Switch -->
	<div
	    id="statusSwitch"
	    class="status-switch ${currentStatus eq 'BREAK' ? 'break' : ''}">

	    <!-- Sliding background -->
	    <div class="switch-slider"></div>
	    <!-- STUDYING -->
	    <form
	        id="studyStatusForm"
	        class="status-form"
	        action="${pageContext.request.contextPath}/updateRoomStatus"
	        method="post">
	
	        <input
	            type="hidden"
	            name="roomId"
	            value="${roomId}">
	
	        <input
	            type="hidden"
	            name="status"
	            value="STUDYING">
	
	        <button
	            id="studyButton"
	            class="switch-option ${currentStatus eq 'STUDYING' ? 'active' : ''}"
	            type="submit">
	            <span class="switch-icon">📖</span>
	            <span>学習中</span>
	        </button>
	    </form>
	
	    <!-- BREAK -->
	    <form
	        id="breakStatusForm"
	        class="status-form"
	        action="${pageContext.request.contextPath}/updateRoomStatus"
	        method="post">
	
	        <input
	            type="hidden"
	            name="roomId"
	            value="${roomId}">
	
	        <input
	            type="hidden"
	            name="status"
	            value="BREAK">
	
	        <button
	            id="breakButton"
	            class="switch-option ${currentStatus eq 'BREAK' ? 'active' : ''}"
	            type="submit">
	            <span class="switch-icon">☕</span>
	            <span>休憩中</span>
	        </button>
	    </form>
	</div>
</aside>

<div id="studyRoomConfig" hidden
     data-room-id="<c:out value='${roomId}'/>"
     data-room-type="SYNC"
     data-current-user-id="<c:out value='${currentUserId}'/>"
     data-context-path="<c:out value='${pageContext.request.contextPath}'/>"
     data-room-end-time="<c:out value='${roomEndTime}'/>"
     data-room-start-time="<c:out value='${roomStartTime}'/>"></div>
<script>
    window.roomEndTime = "<c:out value='${roomEndTime}'/>";
    window.roomStartTime = "<c:out value='${roomStartTime}'/>";
    window.roomType = "同期部屋";
</script>

<script
    src="${pageContext.request.contextPath}/resources/js/studyRoom.js?v=20261111-heartbeat">
</script>
</body>
</html>