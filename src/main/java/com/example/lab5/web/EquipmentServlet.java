package com.example.lab5.web;

import com.example.lab5.model.User;
import com.example.lab5.service.BorrowService;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.time.LocalDate;
import java.util.List;
import java.util.ArrayList;

/** 设备清单：借用流程的入口页，学生从这里发起申请。 */
public class EquipmentServlet extends BaseServlet {

    private final BorrowService borrowService = new BorrowService();

    @Override
    protected void handle(HttpServletRequest req, HttpServletResponse resp, User user) throws Exception {
        String keyword = param(req, "keyword");
        List<com.example.lab5.model.Equipment> list = borrowService.listEquipment(keyword);
        req.setAttribute("equipments", list);
        req.setAttribute("keyword", keyword);
        req.setAttribute("today", LocalDate.now());
        req.setAttribute("maxDate", LocalDate.now().plusDays(30));
        req.setAttribute("flash", flash(req));
        render(req, resp, "/WEB-INF/views/equipment-list.jsp");
    }
}
