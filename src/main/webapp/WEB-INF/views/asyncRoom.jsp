<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<!DOCTYPE html>
<html lang="ja">
<head>
<meta charset="UTF-8">
<meta name="viewport"
    content="width=device-width, initial-scale=1.0">
<title>非同期部屋</title>
<link rel="stylesheet"
    href="${pageContext.request.contextPath}/resources/css/app.css">
<link rel="stylesheet"
    href="${pageContext.request.contextPath}/resources/css/syncRooms.css">
</head>
<body>
<div class="mobile-container">
    <!-- Header -->
    <jsp:include page="includes/header.jsp" />
    <div class="page">
        <!-- ================================= -->
        <!-- Page Header -->
        <!-- ================================= -->
        <header class="page-header">
            <h2 class="page-title">
                非同期部屋
            </h2>
            <p class="page-description">
                自分の好きな時間に学習できます
            </p>
        </header>
        <!-- ================================= -->
        <!-- Async Room -->
        <!-- ================================= -->
        <div class="async-room-card">
            <div class="async-room-icon">
                📚
            </div>
            <h3>
                ${roomName}
            </h3>
            <p>
                時間を気にせず、自分のペースで学習できます。
            </p>

            <button
                type="button"
                class="btn btn-primary"
                onclick="openGoalModal()">
                入室する
            </button>
        </div>


        <!-- ================================= -->
        <!-- Goal Selection Modal -->
        <!-- Same modal as syncRooms.jsp -->
        <!-- ================================= -->
        <div id="goalModal"
             class="goal-modal">
            <!-- Background -->
            <div class="goal-modal-overlay"
                 onclick="closeGoalModal()">
            </div>
            
            
            <!-- Modal -->
            <div class="goal-modal-content">
                <div class="goal-modal-header">
                    <h2>
                        学習目標を選択
                    </h2>
                    <button
                        type="button"
                        class="goal-modal-close"
                        onclick="closeGoalModal()">
                        ×
                    </button>
                </div>
                <p class="goal-modal-description">
                    この部屋で学習する目標を選択してください。
                </p>
                <form
                    action="${pageContext.request.contextPath}/joinAsyncRoom"
                    method="post">
                    <!-- Async room ID -->
                    <input
                        type="hidden"
                        name="roomId"
                        value="${roomId}">
                        
                        
                    <!-- ========================= -->
                    <!-- Goal List -->
                    <!-- ========================= -->

                    <div class="goal-list">
                        <c:choose>
                            <c:when test="${not empty goals}">
                                <c:forEach
                                    var="goal"
                                    items="${goals}">
                                    <label class="goal-option">
                                        <input
                                            type="radio"
                                            name="goalId"
                                            value="${goal.goalId}"
                                            required>
                                        <div class="goal-option-content">
                                            <div class="goal-name">
                                                ${goal.goalName}
                                            </div>
                                            <div class="goal-time">
                                                目標時間：
                                                ${goal.studyDurationLabel}
                                            </div>
                                        </div>
                                    </label>
                                </c:forEach>
                            </c:when>
                            <c:otherwise>
                                <div class="no-goal-message">
                                    <p>
                                        学習目標が登録されていません。
                                    </p>
                                    <a href="${pageContext.request.contextPath}/history">
                                        学習目標を登録する
                                    </a>
                                </div>
                            </c:otherwise>
                        </c:choose>
                    </div>


                    <!-- ========================= -->
                    <!-- Buttons -->
                    <!-- ========================= -->

                    <c:if test="${not empty goals}">
                        <div class="goal-modal-actions">
                            <button
                                type="button"
                                class="btn btn-secondary"
                                onclick="closeGoalModal()">
                                キャンセル
                            </button>
                            <button
                                type="submit"
                                class="btn btn-primary">
                                この目標で入室
                            </button>
                        </div>
                    </c:if>
                </form>
            </div>
        </div>
    </div>
</div>

<script>

/* =================================
   Goal Selection Modal
   ================================= */

function openGoalModal() {
    const modal =
        document.getElementById("goalModal");
    if (!modal) {
        return;
    }
    modal.classList.add("show");
    document.body.classList.add("modal-open");
}

function closeGoalModal() {
    const modal =
        document.getElementById("goalModal");
    if (!modal) {
        return;
    }
    modal.classList.remove("show");
    document.body.classList.remove("modal-open");
}


/* =================================
   Prevent double submit
   ================================= */
const forms =
    document.querySelectorAll("form");
forms.forEach(form => {
    form.addEventListener("submit", function() {
        const button =
            form.querySelector(
                "button[type='submit']"
            );
        if (button && !button.disabled) {
            button.disabled = true;
            button.innerHTML = "入室中...";
        }
    });
});

</script>
</body>
</html>