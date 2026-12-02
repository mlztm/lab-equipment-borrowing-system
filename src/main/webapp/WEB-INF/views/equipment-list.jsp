<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>设备清单 - 校园实验室设备借用系统</title>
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
    <div class="menu">
        <a class="active" href="${pageContext.request.contextPath}/equipment/list">设备清单</a>
        <a href="${pageContext.request.contextPath}/borrow/list">借用申请</a>
    </div>
</div>

<div class="container">
    <c:if test="${not empty error}">
        <div class="alert">${error}</div>
    </c:if>
    <c:forEach var="msg" items="${flash}">
        <div class="flash">${msg}</div>
    </c:forEach>

    <div class="card">
        <h2>设备清单</h2>
        <form class="toolbar" method="get" action="${pageContext.request.contextPath}/equipment/list">
            <input type="text" name="keyword" value="${keyword}" placeholder="按名称 / 类别 / 实验室搜索">
            <button type="submit">搜索</button>
            <a class="btn ghost" href="${pageContext.request.contextPath}/equipment/list">重置</a>
            <span class="hint">共 ${fn:length(equipments)} 台</span>
        </form>

        <table>
            <thead>
            <tr>
                <th>ID</th><th>设备名称</th><th>类别</th><th>存放实验室</th>
                <th>总库存</th><th>可借</th><th>状态</th><th>申请</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="e" items="${equipments}">
                <tr>
                    <td>${e.id}</td>
                    <td>${e.name}</td>
                    <td>${e.category}</td>
                    <td>${e.labRoom}</td>
                    <td>${e.totalQuantity}</td>
                    <td>${e.availableQuantity}</td>
                    <td><span class="tag ${e.status.tagClass}">${e.status.label}</span></td>
                    <td>
                        <c:choose>
                            <c:when test="${e.status.borrowable}">
                                <button type="button" class="mini"
                                        onclick="openApply(${e.id}, '${e.name}', ${e.availableQuantity})">申请借用</button>
                            </c:when>
                            <c:otherwise>
                                <span class="hint">不可申请</span>
                            </c:otherwise>
                        </c:choose>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>

    <div class="card">
        <h2 id="applyTitle">提交借用申请</h2>
        <form id="applyForm" method="post" action="${pageContext.request.contextPath}/borrow/apply">
            <input type="hidden" id="equipmentId" name="equipmentId" value="">
            <div class="grid">
                <div class="field">
                    <label>设备</label>
                    <input type="text" id="equipmentName" value="（请先在上方选择设备）" readonly>
                </div>
                <div class="field">
                    <label for="quantity">借用数量</label>
                    <input type="number" id="quantity" name="quantity" min="1" value="1">
                </div>
                <div class="field">
                    <label for="borrowDate">借用开始日期（不早于今天 ${today}）</label>
                    <input type="date" id="borrowDate" name="borrowDate" min="${today}" value="${today}">
                </div>
                <div class="field">
                    <label for="returnDate">归还日期（须晚于开始日期，最长 30 天）</label>
                    <input type="date" id="returnDate" name="returnDate" min="${today}">
                </div>
            </div>
            <div class="field" style="margin-top:12px">
                <label for="reason">借用事由（至少 5 个字）</label>
                <textarea id="reason" name="reason" placeholder="例如：数字电路课程实验，需测量信号波形"></textarea>
            </div>
            <div style="margin-top:12px">
                <button type="submit">提交申请</button>
            </div>
        </form>
    </div>

    <div class="card">
        <h2>系统业务规则</h2>
        <ul class="rules">
            <li>借用开始日期不得早于今天；归还日期须晚于开始日期，单次最长 30 天。</li>
            <li>维修中、已借完的设备不可申请，申请数量不得超过当前可借数量。</li>
            <li>审批通过时才扣减库存；扣减后设备状态由数量自动派生为"库存紧张 / 已借完"，不可再申请。</li>
            <li>同一申请只能审批一次；归还后库存恢复，状态重新派生。</li>
            <li>学生只能查看自己的申请，只有管理员和教师可以审批、借出、归还。</li>
        </ul>
    </div>
</div>

<script>
    function openApply(id, name, available) {
        document.getElementById('equipmentId').value = id;
        document.getElementById('equipmentName').value = name;
        document.getElementById('quantity').max = available;
        document.getElementById('applyTitle').innerText = '提交借用申请 · ' + name;
        document.getElementById('reason').focus();
    }
</script>
</body>
</html>
