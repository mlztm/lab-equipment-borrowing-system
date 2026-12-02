package com.example.lab5.web;

import com.example.lab5.model.User;
import com.example.lab5.service.BusinessException;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;

/**
 * 所有页面 Servlet 的基类，统一三件事：编码、登录校验、异常分流。
 * 子类只关心取参数、调 Service、放数据、转发。
 */
public abstract class BaseServlet extends HttpServlet {

    protected static final String SESSION_USER = "loginUser";

    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");
        User user = currentUser(req);
        if (user == null) {
            String target = req.getRequestURI() + (req.getQueryString() == null ? "" : "?" + req.getQueryString());
            req.getSession().setAttribute("redirectAfterLogin", target);
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        try {
            handle(req, resp, user);
        } catch (BusinessException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("form", collectParams(req));
            render(req, resp, errorView());
        } catch (Exception e) {
            log("业务处理失败: " + req.getRequestURI(), e);
            req.setAttribute("error", "系统繁忙：" + e.getClass().getSimpleName());
            render(req, resp, errorView());
        }
    }

    protected abstract void handle(HttpServletRequest req, HttpServletResponse resp, User user)
            throws Exception;

    /** 出错时回到哪个页面，默认错误页。表单类 Servlet 覆写为原表单，保留用户已填内容。 */
    protected String errorView() {
        return "/WEB-INF/views/error.jsp";
    }

    protected void render(HttpServletRequest req, HttpServletResponse resp, String view)
            throws ServletException, IOException {
        RequestDispatcher rd = req.getRequestDispatcher(view);
        rd.forward(req, resp);
    }

    protected User currentUser(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session == null ? null : (User) session.getAttribute(SESSION_USER);
    }

    protected String param(HttpServletRequest req, String name) {
        String v = req.getParameter(name);
        return v == null ? "" : v.trim();
    }

    private java.util.Map<String, String> collectParams(HttpServletRequest req) {
        java.util.Map<String, String> map = new java.util.HashMap<String, String>();
        java.util.Enumeration<String> names = req.getParameterNames();
        while (names.hasMoreElements()) {
            String n = names.nextElement();
            map.put(n, req.getParameter(n));
        }
        return map;
    }

    @SuppressWarnings("unchecked")
    protected List<String> flash(HttpServletRequest req) {
        HttpSession session = req.getSession();
        Object v = session.getAttribute("flash");
        session.removeAttribute("flash");
        return (List<String>) v;
    }

    protected void flash(HttpServletRequest req, String message) {
        java.util.List<String> list = new java.util.ArrayList<String>();
        list.add(message);
        req.getSession().setAttribute("flash", list);
    }
}
