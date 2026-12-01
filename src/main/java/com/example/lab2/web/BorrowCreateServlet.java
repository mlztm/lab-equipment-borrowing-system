package com.example.lab2.web;

import com.example.lab2.dao.JdbcBorrowDao;
import com.example.lab2.model.BorrowRecord;
import com.example.lab2.service.BorrowService;
import com.example.lab2.service.BusinessException;
import com.example.lab2.service.ServiceException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

@WebServlet(name = "borrowCreateServlet", urlPatterns = "/borrows/new")
public class BorrowCreateServlet extends HttpServlet {
    private BorrowService borrowService;

    @Override
    public void init() {
        borrowService = new BorrowService(new JdbcBorrowDao());
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute(
                "expectedTimeDefault",
                LocalDateTime.now().plusDays(1).withSecond(0).withNano(0)
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm"))
        );
        request.getRequestDispatcher("/WEB-INF/views/borrow-form.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<String> errors = new ArrayList<>();

        BorrowRecord record = new BorrowRecord();
        record.setEquipmentName(request.getParameter("equipmentName"));
        record.setBorrowerName(request.getParameter("borrowerName"));
        record.setBorrowPurpose(request.getParameter("borrowPurpose"));

        String timeValue = request.getParameter("expectedBorrowTime");
        try {
            record.setExpectedBorrowTime(
                    timeValue == null || timeValue.trim().isEmpty()
                            ? null
                            : LocalDateTime.parse(timeValue)
            );
        } catch (DateTimeParseException e) {
            errors.add("预计借用时间格式不正确");
        }

        try {
            borrowService.add(record);
            response.sendRedirect(request.getContextPath() + "/borrows?created=1");
        } catch (BusinessException e) {
            errors.addAll(e.getMessages());
            showFormWithErrors(request, response, record, timeValue, errors);
        } catch (ServiceException exception) {
            getServletContext().log("新增借用记录失败", exception);
            errors.add("保存失败，请检查数据库连接后重试。");
            showFormWithErrors(request, response, record, timeValue, errors);
        }
    }

    private void showFormWithErrors(
            HttpServletRequest request,
            HttpServletResponse response,
            BorrowRecord record,
            String timeValue,
            List<String> errors
    ) throws ServletException, IOException {
        request.setAttribute("errors", errors);
        request.setAttribute("equipmentValue", record.getEquipmentName());
        request.setAttribute("borrowerValue", record.getBorrowerName());
        request.setAttribute("purposeValue", record.getBorrowPurpose());
        request.setAttribute("expectedTimeValue", timeValue);
        request.getRequestDispatcher("/WEB-INF/views/borrow-form.jsp").forward(request, response);
    }
}
