<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    // 首页只做入口跳转，不放任何业务逻辑
    response.sendRedirect(request.getContextPath() + "/borrow/list");
%>
