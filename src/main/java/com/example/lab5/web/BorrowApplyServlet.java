package com.example.lab5.web;

import com.example.lab5.model.User;
import com.example.lab5.service.BorrowService;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/** 提交借用申请。成功后重定向到申请列表，避免刷新重复提交。 */
public class BorrowApplyServlet extends BaseServlet {

    private final BorrowService borrowService = new BorrowService();

    @Override
    protected void handle(HttpServletRequest req, HttpServletResponse resp, User user) throws Exception {
        long equipmentId;
        int quantity;
        try {
            equipmentId = Long.parseLong(param(req, "equipmentId"));
            quantity = Integer.parseInt(param(req, "quantity"));
        } catch (NumberFormatException e) {
            throw new com.example.lab5.service.BusinessException("设备或数量参数不合法");
        }
        long id = borrowService.apply(user, equipmentId, quantity, param(req, "reason"),
                param(req, "borrowDate"), param(req, "returnDate"));
        flash(req, "申请已提交，单号为 #" + id + "，等待管理员或教师审批");
        resp.sendRedirect(req.getContextPath() + "/borrow/list?role=student");
    }

    /** 参数不合法时回到设备清单，并保留关键词。 */
    @Override
    protected String errorView() {
        return "/WEB-INF/views/error.jsp";
    }
}
