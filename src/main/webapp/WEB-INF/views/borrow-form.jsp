<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>新增实验室设备借用申请</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/style.css">
</head>
<body>
<main class="shell form-shell">
    <header class="topbar">
        <div class="brand">
            <div class="brand-mark">EE</div>
            <div>
                <h1>校园实验室设备借用</h1>
                <p>JavaEE8 AI辅助编程与个人项目MVP</p>
            </div>
        </div>
        <div class="session-box">
            <span class="tech-pill">新增核心实体</span>
            <a class="button button-secondary button-compact"
               href="${pageContext.request.contextPath}/borrows">返回列表</a>
        </div>
    </header>

    <section class="hero">
        <div>
            <h2>新增借用申请</h2>
            <p>Servlet 接收表单，Service 执行业务校验，DAO 使用 PreparedStatement 写入数据库。</p>
        </div>
    </section>

    <div class="mvc-strip" aria-label="请求路径">
        <span>POST 表单</span>
        <span>→ BorrowCreateServlet</span>
        <span>→ BorrowService</span>
        <span>→ BorrowDao</span>
        <span>→ MySQL</span>
    </div>

    <c:if test="${not empty errors}">
        <div class="alert alert-error">
            <strong>请修正以下问题：</strong>
            <ul>
                <c:forEach var="error" items="${errors}">
                    <li><c:out value="${error}"/></li>
                </c:forEach>
            </ul>
        </div>
    </c:if>

    <section class="panel form-panel">
        <form method="post" action="${pageContext.request.contextPath}/borrows/new">
            <div class="form-grid">
                <div class="field">
                    <label for="equipmentName">设备名称</label>
                    <input id="equipmentName" name="equipmentName" type="text" maxlength="60"
                           placeholder="例如：网络分析仪"
                           value="<c:out value="${equipmentValue}"/>" required>
                    <small>必填，最多 60 个字符。</small>
                </div>
                <div class="field">
                    <label for="borrowerName">借用人</label>
                    <input id="borrowerName" name="borrowerName" type="text" maxlength="30"
                           placeholder="请输入姓名"
                           value="<c:out value="${borrowerValue}"/>" required>
                    <small>必填，最多 30 个字符。</small>
                </div>
                <div class="field full">
                    <label for="borrowPurpose">借用用途</label>
                    <textarea id="borrowPurpose" name="borrowPurpose" maxlength="120"
                              placeholder="说明课程实验或项目用途" required><c:out value="${purposeValue}"/></textarea>
                    <small>必填，最多 120 个字符。</small>
                </div>
                <div class="field full">
                    <label for="expectedBorrowTime">预计借用时间</label>
                    <input id="expectedBorrowTime" name="expectedBorrowTime" type="datetime-local"
                           value="<c:out value="${empty expectedTimeValue ? expectedTimeDefault : expectedTimeValue}"/>"
                           required>
                    <small>Service 层会再次校验，时间不能早于当前时间。</small>
                </div>
            </div>
            <div class="form-actions">
                <a class="button button-secondary" href="${pageContext.request.contextPath}/borrows">取消</a>
                <button class="button button-primary" type="submit">提交借用申请</button>
            </div>
        </form>
    </section>
</main>
</body>
</html>
