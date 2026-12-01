<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>实验室设备借用记录</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/style.css">
</head>
<body>
<main class="shell">
    <header class="topbar">
        <div class="brand">
            <div class="brand-mark">EE</div>
            <div>
                <h1>校园实验室设备借用</h1>
                <p>JavaEE8 AI辅助编程与个人项目MVP</p>
            </div>
        </div>
        <div class="session-box">
            <span class="tech-pill">Tomcat 9 · JDK 8 · MySQL 8</span>
            <span class="session-user">登录用户：<c:out value="${sessionScope.loginUser}"/></span>
            <a class="button button-secondary button-compact"
               href="${pageContext.request.contextPath}/logout">注销</a>
        </div>
    </header>

    <section class="hero">
        <div>
            <h2>设备借用记录</h2>
            <p>登录后查询和新增借用记录，请求由 Session、Filter、Service、DAO 与 JSTL 页面协同处理。</p>
        </div>
        <a class="button button-primary" href="${pageContext.request.contextPath}/borrows/new">
            <span>＋</span> 新增借用申请
        </a>
    </section>

    <div class="mvc-strip" aria-label="请求路径">
        <span>浏览器</span>
        <span>→ Servlet</span>
        <span>→ Service</span>
        <span>→ DAO</span>
        <span>→ MySQL</span>
        <span>→ JSP</span>
    </div>

    <c:if test="${created}">
        <div class="alert alert-success">
            设备借用申请已保存。请确认下方列表出现了刚刚提交的记录。
        </div>
    </c:if>

    <c:if test="${not empty pageError}">
        <div class="alert alert-error"><c:out value="${pageError}"/></div>
    </c:if>

    <section class="summary">
        <div class="summary-card accent">
            <span>当前记录</span>
            <strong><c:out value="${fn:length(records)}"/> 条</strong>
        </div>
        <div class="summary-card">
            <span>核心实体</span>
            <strong>借用记录</strong>
        </div>
        <div class="summary-card">
            <span>数据来源</span>
            <strong>MySQL 8</strong>
        </div>
    </section>

    <section class="panel">
        <div class="panel-head">
            <div>
                <h3>借用申请列表</h3>
                <p>按创建时间倒序显示，最新提交的记录位于最上方。</p>
            </div>
            <a class="button button-secondary" href="${pageContext.request.contextPath}/borrows">刷新列表</a>
        </div>
        <div class="table-wrap">
            <table>
                <thead>
                <tr>
                    <th class="id-col">编号</th>
                    <th class="equipment-col">设备名称</th>
                    <th class="borrower-col">借用人</th>
                    <th class="purpose-col">借用用途</th>
                    <th class="time-col">预计借用时间</th>
                    <th class="created-col">创建时间</th>
                </tr>
                </thead>
                <tbody>
                <c:choose>
                    <c:when test="${empty records}">
                        <tr>
                            <td colspan="6" class="empty">暂无借用记录，请先新增一条申请。</td>
                        </tr>
                    </c:when>
                    <c:otherwise>
                        <c:forEach var="record" items="${records}">
                            <tr>
                                <td class="id-col">#<c:out value="${record.id}"/></td>
                                <td class="equipment-col"><c:out value="${record.equipmentName}"/></td>
                                <td class="borrower-col"><c:out value="${record.borrowerName}"/></td>
                                <td class="purpose-col"><c:out value="${record.borrowPurpose}"/></td>
                                <td class="time-col"><c:out value="${record.expectedBorrowTimeText}"/></td>
                                <td class="created-col"><c:out value="${record.createdAtText}"/></td>
                            </tr>
                        </c:forEach>
                    </c:otherwise>
                </c:choose>
                </tbody>
            </table>
        </div>
    </section>
</main>
</body>
</html>
