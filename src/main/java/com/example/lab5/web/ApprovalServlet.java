package com.example.lab5.web;

import com.example.lab5.model.User;
import com.example.lab5.service.BorrowService;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/** 审批动作统一入口：action=approve|reject|borrow|return，一次处理一种状态迁移。 */
public class ApprovalServlet extends BaseServlet {

    private final BorrowService borrowService = new BorrowService();

    @Override
    protected void handle(HttpServletRequest req, HttpServletResponse resp, User user) throws Exception {
        long requestId = Long.parseLong(param(req, "id"));
        String action = param(req, "action");
        String comment = param(req, "comment");

        if ("approve".equals(action)) {
            borrowService.approve(user, requestId, comment);
            flash(req, "申请 #" + requestId + " 已批准，库存已扣减");
        } else if ("reject".equals(action)) {
            borrowService.reject(user, requestId, comment);
            flash(req, "申请 #" + requestId + " 已驳回");
        } else if ("borrow".equals(action)) {
            borrowService.markBorrowed(user, requestId);
            flash(req, "申请 #" + requestId + " 已确认借出");
        } else if ("return".equals(action)) {
            borrowService.returnEquipment(user, requestId);
            flash(req, "申请 #" + requestId + " 已归还，库存已恢复");
        } else {
            throw new com.example.lab5.service.BusinessException("未知的审批动作：" + action);
        }
        resp.sendRedirect(req.getContextPath() + "/borrow/list");
    }
}
