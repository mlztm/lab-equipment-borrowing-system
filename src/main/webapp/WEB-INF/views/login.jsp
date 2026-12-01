<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>登录 - 校园实验室设备借用</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/style.css">
</head>
<body class="login-page">
<main class="login-card">
    <div class="brand">
        <div class="brand-mark">EE</div>
        <div>
            <h1>校园实验室设备借用</h1>
            <p>JavaEE8 AI辅助编程与个人项目MVP</p>
        </div>
    </div>

    <c:if test="${param.reason == 'required'}">
        <div class="alert alert-error">该页面需要登录，受保护请求已被 AuthFilter 拦截。</div>
    </c:if>
    <c:if test="${param.logout == '1'}">
        <div class="alert alert-success">会话已注销，请重新登录。</div>
    </c:if>
    <c:if test="${not empty error}">
        <div class="alert alert-error"><c:out value="${error}"/></div>
    </c:if>

    <form method="post" action="${pageContext.request.contextPath}/login">
        <div class="field">
            <label for="username">账号</label>
            <input id="username" name="username" autocomplete="username"
                   value="<c:out value="${username}"/>" placeholder="请输入账号" required>
        </div>
        <div class="field">
            <label for="password">密码</label>
            <input id="password" name="password" type="password"
                   autocomplete="current-password" placeholder="请输入密码" required>
        </div>
        <button class="button button-primary login-button" type="submit">登录</button>
    </form>
    <p class="login-tip">实验账号：admin　实验密码：Admin@123</p>
</main>
</body>
</html>
