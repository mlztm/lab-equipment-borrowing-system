package com.example.lab2.web;

import com.example.lab2.dao.JdbcBorrowDao;
import com.example.lab2.model.BorrowRecord;
import com.example.lab2.service.BorrowService;
import com.example.lab2.service.ServiceException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Collections;
import java.util.List;

@WebServlet(name = "borrowListServlet", urlPatterns = "/borrows")
public class BorrowListServlet extends HttpServlet {
    private BorrowService borrowService;

    @Override
    public void init() {
        borrowService = new BorrowService(new JdbcBorrowDao());
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            List<BorrowRecord> records = borrowService.listAll();
            request.setAttribute("records", records);
            request.setAttribute("created", "1".equals(request.getParameter("created")));
        } catch (ServiceException exception) {
            getServletContext().log("查询借用记录失败", exception);
            request.setAttribute("records", Collections.emptyList());
            request.setAttribute(
                    "pageError",
                    "借用记录查询失败，请检查 MySQL 连接和表结构。"
            );
        }
        request.getRequestDispatcher("/WEB-INF/views/borrow-list.jsp").forward(request, response);
    }
}
