<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<!DOCTYPE html>
<html lang="ja">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>学習履歴 | Focus Together</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/app.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/history.css">
</head>
<body>
<div class="mobile-container">
    <jsp:include page="includes/header.jsp" />
    <jsp:include page="includes/asyncGoalModal.jsp" />
    <main class="page history-page">
        <section class="history-header">
            <h2>📈 学習履歴</h2>
            <p>学習時間を振り返り、目標ごとの進捗を確認できます。</p>
        </section>

        <c:if test="${not empty successMessage}">
            <div class="message message-success history-message" role="status"><c:out value="${successMessage}" /></div>
        </c:if>
        <c:if test="${not empty errorMessage}">
            <div class="message message-error history-message" role="alert"><c:out value="${errorMessage}" /></div>
        </c:if>

        <section class="history-summary" aria-label="学習時間のサマリー">
            <article class="summary-card">
                <div class="summary-title">今週（月曜〜今日）</div>
                <div class="summary-time"><c:out value="${weekStudyTime}" /></div>
                <div class="summary-note">今週の合計学習時間</div>
            </article>
            <article class="summary-card">
                <div class="summary-title">今月</div>
                <div class="summary-time"><c:out value="${monthStudyTime}" /></div>
                <div class="summary-note">今月1日から今日まで</div>
            </article>
            <article class="summary-card">
                <div class="summary-title">先月</div>
                <div class="summary-time"><c:out value="${lastMonthStudyTime}" /></div>
                <div class="summary-note">先月1日から月末まで</div>
            </article>
        </section>

        <section class="history-section goal-section">
            <div class="section-heading goal-header">
                <div>
                    <h3>🎯 学習目標</h3>
                    <p>目標ごとの予定時間と、これまでの学習実績です。</p>
                </div>
                <button id="toggleGoalForm" type="button" class="btn btn-primary btn-small" aria-expanded="false" aria-controls="goalFormContainer">＋ 追加</button>
            </div>

            <div id="goalFormContainer" class="goal-form-container">
                <form action="${pageContext.request.contextPath}/addGoal" method="post" class="goal-form">
                    <div class="input-group">
                        <label class="input-label" for="goalName">学習目標</label>
                        <input id="goalName" type="text" name="goalName" class="input" maxlength="50" placeholder="例：ネットワーク基礎" required>
                    </div>
                    <div class="input-group">
                        <label class="input-label" for="studyDuration">予定学習時間</label>
                        <div class="duration-input-row">
                            <input id="studyDuration" type="number" name="studyDuration" class="input" min="1" max="1000000" placeholder="例：60" required>
                            <select id="studyDurationUnit" name="studyDurationUnit" class="input" aria-label="予定学習時間の単位">
                                <option value="minutes" selected>分</option>
                                <option value="hours">時間</option>
                            </select>
                        </div>
                        <small class="input-help">学習履歴の実績と比較するための合計学習時間です。</small>
                    </div>
                    <div class="input-group">
                        <label class="input-label" for="targetDate">目標期限（任意）</label>
                        <input id="targetDate" type="date" name="targetDate" class="input">
                        <small class="input-help">資格取得など、数週間・数か月かけて達成する目標は期限を設定できます。</small>
                    </div>
                    <div class="goal-form-actions">
                        <button type="submit" class="btn btn-primary">目標を保存</button>
                        <button id="cancelGoalForm" type="button" class="btn btn-secondary">キャンセル</button>
                    </div>
                </form>
            </div>

            <div class="table-scroll">
                <table class="goal-table">
                    <thead>
                        <tr>
                            <th scope="col">目標</th>
                            <th scope="col">予定学習時間</th>
                            <th scope="col">目標期限</th>
                            <th scope="col">実績時間</th>
                            <th scope="col">進捗</th>
                            <th scope="col">操作</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:choose>
                            <c:when test="${not empty goalList}">
                                <c:forEach var="goal" items="${goalList}">
                                    <tr>
                                        <td class="goal-name-cell"><c:out value="${goal.goalName}" /></td>
                                        <td><c:out value="${goal.studyDurationLabel}" /></td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${not empty goal.targetDate}"><c:out value="${goal.targetDate}" /></c:when>
                                                <c:otherwise>未設定</c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td><c:out value="${goalStudyTimeMap[goal.goalId]}" /></td>
                                        <td class="progress-cell">
                                            <div class="goal-progress-track" aria-label="進捗 ${goalProgressMap[goal.goalId]}%">
                                                <div class="goal-progress-fill" style="width: ${goalProgressMap[goal.goalId]}%;"></div>
                                            </div>
                                            <span class="progress-label"><c:out value="${goalProgressMap[goal.goalId]}" />%</span>
                                        </td>
                                        <td>
                                            <form action="${pageContext.request.contextPath}/deleteGoal" method="post" class="delete-goal-form">
                                                <input type="hidden" name="goalId" value="${goal.goalId}">
                                                <button type="submit" class="delete-button" aria-label="学習目標を削除" title="目標を削除">🗑</button>
                                            </form>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </c:when>
                            <c:otherwise>
                                <tr><td colspan="6" class="empty-table-message">まだ学習目標がありません。「＋ 追加」から最初の目標を登録しましょう。</td></tr>
                            </c:otherwise>
                        </c:choose>
                    </tbody>
                </table>
            </div>
        </section>

        <section class="history-section session-section">
            <div class="section-heading">
                <div>
                    <h3>🕒 最近の学習記録</h3>
                    <p>最新20件を表示しています。時間は学習セッションの開始・終了時刻から計算しています。</p>
                </div>
            </div>
            <div class="table-scroll">
                <table class="session-table">
                    <thead>
                        <tr>
                            <th scope="col">開始日時</th>
                            <th scope="col">学習目標</th>
                            <th scope="col">部屋</th>
                            <th scope="col">学習時間</th>
                            <th scope="col">状態</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:choose>
                            <c:when test="${not empty sessionHistory}">
                                <c:forEach var="record" items="${sessionHistory}">
                                    <tr>
                                        <td class="date-cell"><c:out value="${record.startedAt}" /></td>
                                        <td><c:out value="${record.goalName}" /></td>
                                        <td><c:out value="${record.roomName}" /></td>
                                        <td class="duration-cell"><c:out value="${record.duration}" /></td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${record.status eq '学習中'}"><span class="session-status status-active">学習中</span></c:when>
                                                <c:otherwise><span class="session-status status-complete">完了</span></c:otherwise>
                                            </c:choose>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </c:when>
                            <c:otherwise>
                                <tr><td colspan="5" class="empty-table-message">学習記録はまだありません。学習部屋で集中した時間がここに表示されます。</td></tr>
                            </c:otherwise>
                        </c:choose>
                    </tbody>
                </table>
            </div>
        </section>
    </main>
</div>
<script>
(function () {
    const toggleButton = document.getElementById("toggleGoalForm");
    const formContainer = document.getElementById("goalFormContainer");
    const goalInput = document.getElementById("goalName");
    const durationInput = document.getElementById("studyDuration");
    const durationUnit = document.getElementById("studyDurationUnit");
    const goalForm = document.querySelector(".goal-form");
    const cancelButton = document.getElementById("cancelGoalForm");

    goalForm.addEventListener("submit", function (event) {
        const value = Number(durationInput.value);
        const multiplier = durationUnit.value === "hours" ? 60 : 1;
        if (!Number.isInteger(value) || value < 1 || value * multiplier > 1000000) {
            event.preventDefault();
            window.alert("予定学習時間を正しく入力してください（最大1,000,000分）。");
            durationInput.focus();
        }
    });

    function setFormVisible(visible) {
        formContainer.classList.toggle("show", visible);
        toggleButton.setAttribute("aria-expanded", String(visible));
        toggleButton.textContent = visible ? "✕ 閉じる" : "＋ 追加";
        if (visible) {
            goalInput.focus();
        }
    }

    toggleButton.addEventListener("click", function () {
        setFormVisible(!formContainer.classList.contains("show"));
    });
    cancelButton.addEventListener("click", function () {
        setFormVisible(false);
    });

    document.querySelectorAll(".delete-goal-form").forEach(function (form) {
        form.addEventListener("submit", function (event) {
            if (!window.confirm("この学習目標を削除しますか？")) {
                event.preventDefault();
            }
        });
    });
})();
</script>

<script src="${pageContext.request.contextPath}/resources/js/asyncGoalModal.js"></script>

</body>
</html>
