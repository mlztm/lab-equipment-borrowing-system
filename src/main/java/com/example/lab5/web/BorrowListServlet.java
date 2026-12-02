package com.example.lab5.web;

import com.example.lab5.model.RequestStatus;
import com.example.lab5.model.User;
import com.example.lab5.service.BorrowService;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.List;

/** 申请列表：学生只看自己的，管理员/教师看全部；审批入口只对管理员/教师渲染。 */
public class BorrowListServlet extends BaseServlet {

    private final BorrowService borrowService = new BorrowService();

    @Override
    protected void handle(HttpServletRequest req, HttpServletResponse resp, User user) throws Exception {
        String statusText = param(req, "status");
        RequestStatus status = statusText.isEmpty() ? null : RequestStatus.valueOf(statusText);

        req.setAttribute("requests", borrowService.listRequests(user, status));
        req.setAttribute("statuses", RequestStatus.values());
        req.setAttribute("currentStatus", status);
        req.setAttribute("canApprove", user.getRole().canApprove());
        req.setAttribute("logs", user.getRole().canApprove() ? borrowService.recentLogs(6) : new ArrayList<>());
        req.setAttribute("flash", flash(req));
        render(req, resp, "/WEB-INF/views/borrow-list.jsp");
    }
}
