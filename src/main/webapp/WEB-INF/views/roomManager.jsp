<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="ja">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>学習部屋管理 | Focus Together</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/app.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/RoomManager.css">
</head>
<body>
<div class="mobile-container">
    <main class="page manager-page">
        <header class="page-header">
            <h1 class="page-title">学習部屋管理</h1>
            <p class="page-description">同期学習部屋の登録・変更・削除を行います。</p>
        </header>

        <section class="manager-toolbar" aria-label="部屋管理操作">
            <div class="manager-list-heading">
                <h2>同期部屋一覧</h2>
                <p>部屋の時間・定員を確認できます。</p>
            </div>
            <form action="${pageContext.request.contextPath}/addRoom" method="get">
                <button class="btn btn-primary" type="submit">＋ 部屋を追加</button>
            </form>
        </section>

        <c:if test="${not empty noticeMessage}">
            <div class="message message-success" role="status"><c:out value="${noticeMessage}" /></div>
        </c:if>
        <c:if test="${not empty errorMessage}">
            <div class="message message-error" role="alert"><c:out value="${errorMessage}" /></div>
        </c:if>

        <section class="manager-room-list" aria-label="同期学習部屋一覧">
            <c:forEach var="room" items="${rooms}">
                <article class="card manager-room-card">
                    <div class="manager-room-main">
                        <div class="manager-room-title-row">
                            <h3 class="manager-room-name"><c:out value="${room.roomName}" /></h3>
                            <span class="badge badge-info">同期部屋</span>
                        </div>
                        <p class="manager-room-time">
                            <span aria-hidden="true">◷</span>
                            <c:out value="${room.startTime}" /> ～ <c:out value="${room.endTime}" />
                        </p>
                        <div class="manager-capacity-row">
                            <span class="manager-capacity-label">現在の参加人数</span>
                            <strong><c:out value="${currentUsersMap[room.roomId]}" default="0" /> / <c:out value="${room.capacity}" /> 人</strong>
                        </div>
                    </div>

                    <div class="manager-room-actions">
                        <form action="${pageContext.request.contextPath}/editRoom" method="get">
                            <input type="hidden" name="roomId" value="${room.roomId}">
                            <button class="btn btn-outline" type="submit">変更</button>
                        </form>
                        <form action="${pageContext.request.contextPath}/deleteRoom" method="post"
                              onsubmit="return confirm('この部屋を削除しますか？');">
                            <input type="hidden" name="roomId" value="${room.roomId}">
                            <button class="btn btn-danger" type="submit">削除</button>
                        </form>
                    </div>
                </article>
            </c:forEach>

            <c:if test="${empty rooms}">
                <div class="card empty-state manager-empty-state">
                    <div class="empty-state-icon" aria-hidden="true">📚</div>
                    <h3 class="empty-state-title">同期部屋がありません</h3>
                    <p class="empty-state-text">「部屋を追加」から最初の学習部屋を登録してください。</p>
                    <form action="${pageContext.request.contextPath}/addRoom" method="get">
                        <button class="btn btn-primary" type="submit">＋ 部屋を追加</button>
                    </form>
                </div>
            </c:if>
        </section>

        <footer class="manager-footer">
            <form action="${pageContext.request.contextPath}/logout" method="post">
                <button class="btn btn-outline manager-logout-button" type="submit">ログアウト</button>
            </form>
        </footer>
    </main>
</div>
</body>
</html>
