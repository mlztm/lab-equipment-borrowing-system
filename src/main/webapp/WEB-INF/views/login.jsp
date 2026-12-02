<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>登录 - 校园实验室设备借用系统</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="topbar">
    <div class="brand">
        <span class="logo">LAB</span>
        <div>
            <h1>校园实验室设备借用系统</h1>
            <p class="sub">JavaEE8 + Tomcat9 + MySQL8</p>
        </div>
    </div>
</div>

<div class="container">
    <div class="login-wrap">
        <div class="card login-card">
            <h2>登录</h2>
            <c:if test="${param.logout == '1'}">
                <div class="flash">已安全退出登录</div>
            </c:if>
            <c:if test="${not empty error}">
                <div class="alert">${error}</div>
            </c:if>
            <%-- 实验七加固点 2：数据库自检失败时，登录页直接提示，避免"能打开但一登录就报错"的困惑 --%>
            <c:if test="${not empty applicationScope.LAB_STARTUP_ERROR}">
                <div class="alert">系统初始化异常：${applicationScope.LAB_STARTUP_ERROR}</div>
            </c:if>
            <form method="post" action="${pageContext.request.contextPath}/login">
                <div class="field">
                    <label for="username">用户名</label>
                    <input type="text" id="username" name="username" value="${username}" autocomplete="username">
                </div>
                <div class="field">
                    <label for="password">密码</label>
                    <input type="password" id="password" name="password" autocomplete="current-password">
                </div>
                <button type="submit">登 录</button>
            </form>
            <p class="hint">演示账号：student / 123456（学生）、teacher / 123456（教师）、admin / admin123（管理员）</p>
        </div>
    </div>
</div>
</body>
</html>
