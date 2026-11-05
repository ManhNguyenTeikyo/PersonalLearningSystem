<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="ja">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><c:choose><c:when test="${mode eq 'edit'}">部屋を変更</c:when><c:otherwise>部屋を追加</c:otherwise></c:choose> | Focus Together</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/app.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/roomForm.css">
</head>
<body>
<div class="mobile-container">
    <c:set var="activePage" value="manager" scope="request" />
    <jsp:include page="includes/header.jsp" />

    <main class="page room-form-page">
        <header class="page-header room-form-page-header">
            <a class="room-form-back" href="${pageContext.request.contextPath}/roomManager" aria-label="部屋一覧に戻る">← 一覧へ戻る</a>
            <h1 class="page-title">
                <c:choose><c:when test="${mode eq 'edit'}">部屋を変更</c:when><c:otherwise>部屋を追加</c:otherwise></c:choose>
            </h1>
            <p class="page-description">同期学習部屋の情報を入力してください。</p>
        </header>

        <c:if test="${not empty errorMessage}">
            <div class="message message-error" role="alert"><c:out value="${errorMessage}" /></div>
        </c:if>

        <form class="card room-form-card"
              action="${pageContext.request.contextPath}/${mode eq 'edit' ? 'updateRoom' : 'insertRoom'}"
              method="post">
            <c:if test="${mode eq 'edit'}">
                <input type="hidden" name="roomId" value="${room.roomId}">
            </c:if>
            <input type="hidden" name="roomType" value="SYNC">

            <div class="room-form-group">
                <label class="form-label" for="roomTypeDisplay">部屋タイプ</label>
                <div class="room-type-display" id="roomTypeDisplay">
                    <span class="room-type-icon" aria-hidden="true">👥</span>
                    <span>同期部屋</span>
                    <span class="badge badge-info">SYNC</span>
                </div>
            </div>

            <div class="room-form-group">
                <label class="form-label" for="roomName">部屋名</label>
                <input class="input" id="roomName" type="text" name="roomName"
                       value="${fn:escapeXml(room.roomName)}"
                       placeholder="例：午前の集中ルーム" maxlength="100" required>
                <small class="room-form-help">利用者が一覧から部屋を見分けられる名前にしてください。</small>
            </div>

            <div class="room-form-group">
                <label class="form-label" for="capacity">最大人数</label>
                <input class="input" id="capacity" type="number" name="capacity"
                       value="${room.capacity > 0 ? room.capacity : 10}" min="1" max="20" required>
                <small class="room-form-help">1～20人の範囲で設定できます。</small>
            </div>

            <div class="room-form-group">
                <label class="form-label" for="startTime">開始時間</label>
                <select class="select" id="startTime" name="startTime" required>
                    <c:forEach var="time" items="${timeList}">
                        <option value="${time}" <c:if test="${startTimeValue eq time}">selected</c:if>><c:out value="${time}" /></option>
                    </c:forEach>
                </select>
            </div>

            <div class="room-form-group">
                <label class="form-label" for="studyTime">学習時間</label>
                <select class="select" id="studyTime" name="studyTime" required>
                    <option value="30" <c:if test="${studyTime eq 30}">selected</c:if>>30分</option>
                    <option value="60" <c:if test="${studyTime eq 60}">selected</c:if>>60分</option>
                    <option value="90" <c:if test="${studyTime eq 90}">selected</c:if>>90分</option>
                    <option value="120" <c:if test="${studyTime eq 120}">selected</c:if>>120分</option>
                    <option value="150" <c:if test="${studyTime eq 150}">selected</c:if>>150分</option>
                    <option value="180" <c:if test="${studyTime eq 180}">selected</c:if>>180分</option>
                </select>
                <small class="room-form-help">終了時間は開始時間と学習時間から自動計算されます。</small>
            </div>

            <div class="room-form-actions">
                <a class="btn btn-outline" href="${pageContext.request.contextPath}/roomManager">キャンセル</a>
                <button class="btn btn-primary" type="submit">
                    <c:choose><c:when test="${mode eq 'edit'}">変更を保存</c:when><c:otherwise>＋ 部屋を追加</c:otherwise></c:choose>
                </button>
            </div>
        </form>
    </main>
</div>
</body>
</html>
