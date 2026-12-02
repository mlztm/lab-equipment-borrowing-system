<%@ page contentType="text/html;charset=UTF-8" language="java" isErrorPage="true" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>操作未完成 - 校园实验室设备借用系统</title>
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
        <div class="who">
            <span>${sessionScope.loginUser.displayName}（${sessionScope.loginUser.roleLabel}）</span>
            <a href="${pageContext.request.contextPath}/logout">退出</a>
        </div>
    </div>
</div>

<div class="container">
    <div class="card">
        <h2>操作未完成</h2>
        <div class="alert">${error}</div>
        <p class="hint">该提示由 Service 层的业务规则或统一异常处理产生，不是数据库报错原文。</p>
        <p style="margin-top:16px">
            <a class="btn ghost" href="${pageContext.request.contextPath}/equipment/list">返回设备清单</a>
            <a class="btn ghost" href="${pageContext.request.contextPath}/borrow/list">返回借用申请</a>
        </p>
    </div>
</div>
</body>
</html>
