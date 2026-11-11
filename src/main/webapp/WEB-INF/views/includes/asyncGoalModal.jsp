<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>

<c:set var="modalGoals" value="${not empty goals ? goals : goalList}" />
    
<!-- ================================= -->
		<!-- Goal Selection Modal -->
		<!-- ================================= -->
		
		<div id="goalModal" class="goal-modal">
		    <!-- Background -->
		    <div class="goal-modal-overlay"
		         onclick="closeGoalModal()">
		    </div>
		    <!-- Modal -->
		    <div class="goal-modal-content">
		        <div class="goal-modal-header">
		            <h2>学習目標を選択</h2>
		            <button type="button"
		                    class="goal-modal-close"
		                    onclick="closeGoalModal()">
		                ×
		            </button>
		        </div>
		        <p class="goal-modal-description">
		            この部屋で学習する目標を選択してください。
		        </p>
		        <form action="${pageContext.request.contextPath}/joinAsyncRoom"
                      data-async-action="${pageContext.request.contextPath}/joinAsyncRoom"
                      data-sync-action="${pageContext.request.contextPath}/joinRoom"
                      method="post" class="goal-selection-form" id="goalSelectionForm">
		            <!-- 選択された部屋 -->
		            <input type="hidden"
		                   id="selectedRoomId"
		                   name="roomId"
		                   value="">
		            <!-- ========================= -->
		            <!-- Goal List -->
		            <!-- ========================= -->
		            <div class="goal-list">
		                <c:choose>
		                    <c:when test="${not empty modalGoals}">
		                        <c:forEach var="goal"
		                                   items="${modalGoals}">
		                            <label class="goal-option">
		                                <input type="radio"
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
		            <c:if test="${not empty modalGoals}">
		                <div class="goal-modal-actions">
		                    <button type="button"
		                            class="btn btn-secondary"
		                            onclick="closeGoalModal()">
		                        キャンセル
		                    </button>
		                    <button type="submit"
		                            class="btn btn-primary">
		                        この目標で入室
		                    </button>
		                </div>
		            </c:if>
		        </form>
		    </div>
		</div>