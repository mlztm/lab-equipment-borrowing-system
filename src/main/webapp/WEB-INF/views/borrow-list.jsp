<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>借用申请 - 校园实验室设备借用系统</title>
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
        <a href="${pageContext.request.contextPath}/equipment/list">设备清单</a>
        <a class="active" href="${pageContext.request.contextPath}/borrow/list">借用申请</a>
    </div>
</div>

<div class="container">
    <c:forEach var="msg" items="${flash}">
        <div class="flash">${msg}</div>
    </c:forEach>

    <div class="card">
        <h2>${canApprove ? '全部借用申请（审批队列）' : '我的借用申请'}</h2>
        <form class="toolbar" method="get" action="${pageContext.request.contextPath}/borrow/list">
            <select name="status" onchange="this.form.submit()">
                <option value="">全部状态</option>
                <c:forEach var="s" items="${statuses}">
                    <option value="${s}" ${currentStatus == s ? 'selected' : ''}>${s.label}</option>
                </c:forEach>
            </select>
            <span class="hint">共 ${fn:length(requests)} 条</span>
        </form>

        <table>
            <thead>
            <tr>
                <th>单号</th><th>设备</th><th>数量</th><th>申请人</th><th>借用期间</th>
                <th>事由</th><th>状态</th><th>审批人 / 意见</th><th>操作</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="r" items="${requests}">
                <tr>
                    <td>#${r.id}</td>
                    <td>${r.equipmentName}</td>
                    <td>${r.quantity}</td>
                    <td>${r.applicant}<c:if test="${not empty r.studentNo}"><br><span class="hint">${r.studentNo}</span></c:if></td>
                    <td>${r.expectedBorrowDate}<br><span class="hint">至 ${r.expectedReturnDate}</span></td>
                    <td style="max-width:180px">${r.reason}</td>
                    <td><span class="tag ${r.statusClass}">${r.statusLabel}</span></td>
                    <td>
                        <c:choose>
                            <c:when test="${empty r.approver}"><span class="hint">—</span></c:when>
                            <c:otherwise>
                                ${r.approver}
                                <c:if test="${not empty r.approvalComment}"><br><span class="hint">${r.approvalComment}</span></c:if>
                            </c:otherwise>
                        </c:choose>
                    </td>
                    <td>
                        <c:choose>
                            <c:when test="${canApprove and r.status == 'PENDING'}">
                                <form method="post" action="${pageContext.request.contextPath}/approval" style="display:inline">
                                    <input type="hidden" name="id" value="${r.id}">
                                    <input type="hidden" name="action" value="approve">
                                    <button class="mini" type="submit">批准</button>
                                </form>
                                <form method="post" action="${pageContext.request.contextPath}/approval" style="display:inline">
                                    <input type="hidden" name="id" value="${r.id}">
                                    <input type="hidden" name="action" value="reject">
                                    <input type="hidden" name="comment" value="库存需留给教学实验">
                                    <button class="mini danger" type="submit">驳回</button>
                                </form>
                            </c:when>
                            <c:when test="${canApprove and r.status == 'APPROVED'}">
                                <form method="post" action="${pageContext.request.contextPath}/approval" style="display:inline">
                                    <input type="hidden" name="id" value="${r.id}">
                                    <input type="hidden" name="action" value="borrow">
                                    <button class="mini ghost" type="submit">确认借出</button>
                                </form>
                            </c:when>
                            <c:when test="${canApprove and r.status == 'BORROWED'}">
                                <form method="post" action="${pageContext.request.contextPath}/approval" style="display:inline">
                                    <input type="hidden" name="id" value="${r.id}">
                                    <input type="hidden" name="action" value="return">
                                    <button class="mini ghost" type="submit">归还入库</button>
                                </form>
                            </c:when>
                            <c:otherwise><span class="hint">—</span></c:otherwise>
                        </c:choose>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>

    <c:if test="${canApprove}">
        <div class="card">
            <h2>操作日志（最近 6 条，由 Service 在事务内写入）</h2>
            <c:forEach var="l" items="${logs}">
                <div class="log-item">
                    <b>${l.action}</b> · ${l.operator} · ${l.targetType}#${l.targetId}
                    · <fmt:formatDate value="${l.createTime}" pattern="yyyy-MM-dd HH:mm:ss"/> — ${l.detail}
                </div>
            </c:forEach>
        </div>
    </c:if>
</div>
</body>
</html>
