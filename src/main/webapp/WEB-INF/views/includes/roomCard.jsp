<%@ page language="java"
    contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>

<%@ taglib prefix="c"
    uri="http://java.sun.com/jsp/jstl/core"%>


<div class="room-card"
     data-start-time="${room.startTime}"
     data-end-time="${room.endTime}"
     data-capacity="${room.capacity}"
     data-current-users="${currentUsers}">
    <div class="room-header">
        <div class="room-title-area">
            <div class="room-time">
                ${room.startTime}～${room.endTime}
            </div>
            <div class="room-name">
                ${room.roomName}
            </div>
            <c:choose>
                <c:when test="${currentUsers >= room.capacity}">
                    <span class="room-status badge badge-danger">
                        満員
                    </span>
                </c:when>
                <c:when test="${canJoin}">
                    <span class="room-status badge badge-success">
                        入室可能
                    </span>
                </c:when>
                <c:otherwise>
                    <span class="room-status badge badge-secondary">
                        入室時間外
                    </span>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
    <div class="room-info">
        <span>
            👥 ${currentUsers}/${room.capacity}
        </span>
    </div>
    <div class="room-footer">
        <c:choose>
            <c:when test="${canJoin}">
                <button type="button" class="btn btn-primary join-button"
			        onclick="openGoalModal('${room.roomId}')">
			    	入室
				</button>
            </c:when>
            <c:otherwise>
                <button type="button" class="btn btn-secondary join-button" disabled>
                    入室できません
                </button>
            </c:otherwise>
        </c:choose>
    </div>
</div>