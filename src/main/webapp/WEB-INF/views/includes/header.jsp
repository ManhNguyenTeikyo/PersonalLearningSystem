<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8"%>
<header class="app-header">
    <div class="header-container">
        <div class="header-logo">
            <div class="logo-circle">
                📚
            </div>
            <div class="logo-text">
                <div class="logo-title">
                    Focus Together
                </div>
                <div class="logo-subtitle">
                    個人学習集中支援システム
                </div>
            </div>
        </div>
    </div>

    <nav class="page-navigation">
        <!-- 同期部屋 -->
        <a href="${pageContext.request.contextPath}/syncRooms"
           class="page-link ${activePage == 'sync' ? 'active' : ''}">
            同期部屋選択
        </a>

        <!-- 非同期部屋 -->
		<a href="${pageContext.request.contextPath}/joinAsyncRoom"
		   id="asyncStudyRoomLink"
		   class="page-link ${activePage == 'async' ? 'active' : ''}"
		   onclick="openGoalModal('','async'); return false;">
		    非同期部屋
		</a>

        <!-- 学習履歴 -->
        <a href="${pageContext.request.contextPath}/history"
           class="page-link ${activePage == 'history' ? 'active' : ''}">
            学習履歴記録
        </a>
    </nav>
 
</header>