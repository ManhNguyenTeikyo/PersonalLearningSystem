<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>

<!DOCTYPE html>
<html lang="ja">

<head>

<meta charset="UTF-8">

<meta name="viewport" content="width=device-width, initial-scale=1.0">

<title><c:choose>
		<c:when test="${mode=='edit'}">
		部屋を変更
	</c:when>

		<c:otherwise>
		部屋を追加
	</c:otherwise>
	</c:choose></title>


<link rel="stylesheet"
	href="${pageContext.request.contextPath}/resources/css/roomForm.css">

</head>


<body>


	<div class="form-page">


		<div class="form-container">


			<!-- ================= HEADER ================= -->

			<header class="form-header">


				<a href="${pageContext.request.contextPath}/roomManager"
					class="back-button"> ← </a>


				<h1>

					<c:choose>

						<c:when test="${mode=='edit'}">
					部屋を変更
				</c:when>

						<c:otherwise>
					部屋を追加
				</c:otherwise>

					</c:choose>


				</h1>


			</header>



			<!-- ================= FORM PANEL ================= -->


			<form class="room-form-panel"
				action="${pageContext.request.contextPath}/${mode=='edit' ? 'updateRoom':'insertRoom'}"
				method="post">



				<c:if test="${mode=='edit'}">

					<input type="hidden" name="id" value="${room.id}">

				</c:if>



				<!-- TYPE -->

				<div class="form-item">


					<label> 部屋タイプ </label>


					<div class="radio-box">

						<input type="radio" checked disabled> <span> 同期部屋 </span>

					</div>


				</div>




				<!-- NAME -->


				<div class="form-item">

					<label> 部屋名 </label> <input class="form-input" type="text"
						name="roomName" value="${room.roomName}"
						placeholder="例：8:00〜9:00ルーム" required>


				</div>




				<!-- CAPACITY -->


				<div class="form-item">


					<label> 最大人数 </label> <input class="form-input" type="number"
						name="capacity" value="${room.capacity}" min="1" max="20" required>


				</div>





				<!-- START TIME -->


				<div class="form-item">


					<label> 開始時間 </label> <select class="form-input" name="startTime">


						<c:forEach var="time" items="${timeList}">


							<option value="${time}"
								<c:if test="${room.startTime==time}">
							selected
						</c:if>>

								${time}</option>


						</c:forEach>


					</select>



				</div>





				<!-- STUDY TIME -->


				<div class="form-item">


					<label> 学習時間 </label> <select class="form-input" name="studyTime">


						<option value="30" ${studyTime==30?'selected':''}>30分</option>


						<option value="60" ${studyTime==60?'selected':''}>60分</option>


						<option value="90" ${studyTime==90?'selected':''}>90分</option>


						<option value="120" ${studyTime==120?'selected':''}>120分
						</option>


						<option value="150" ${studyTime==150?'selected':''}>150分
						</option>


						<option value="180" ${studyTime==180?'selected':''}>180分
						</option>


					</select>


				</div>





				<!-- BUTTON -->


				<div class="form-button-area">


					<button class="save-button" type="submit">


						<c:choose>

							<c:when test="${mode=='edit'}">
							保存
						</c:when>


							<c:otherwise>
							＋ 部屋を追加
						</c:otherwise>


						</c:choose>


					</button>


				</div>




			</form>



		</div>


	</div>



</body>


</html>