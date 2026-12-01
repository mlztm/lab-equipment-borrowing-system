package com.example.lab2.service;

import com.example.lab2.dao.BorrowDao;
import com.example.lab2.dao.DaoException;
import com.example.lab2.model.BorrowRecord;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class BorrowService {
    private final BorrowDao borrowDao;

    public BorrowService(BorrowDao borrowDao) {
        this.borrowDao = borrowDao;
    }

    public List<BorrowRecord> listAll() {
        try {
            return borrowDao.findAll();
        } catch (DaoException exception) {
            throw new ServiceException("借用记录查询失败", exception);
        }
    }

    public long add(BorrowRecord record) throws BusinessException {
        normalize(record);
        List<String> errors = validate(record);
        if (!errors.isEmpty()) {
            throw new BusinessException(errors);
        }
        try {
            return borrowDao.insert(record);
        } catch (DaoException exception) {
            throw new ServiceException("借用申请保存失败", exception);
        }
    }

    private List<String> validate(BorrowRecord record) {
        List<String> errors = new ArrayList<>();
        if (record.getEquipmentName().isEmpty()) {
            errors.add("设备名称不能为空");
        } else if (record.getEquipmentName().length() > 60) {
            errors.add("设备名称不能超过60个字符");
        }
        if (record.getBorrowerName().isEmpty()) {
            errors.add("借用人不能为空");
        } else if (record.getBorrowerName().length() > 30) {
            errors.add("借用人不能超过30个字符");
        }
        if (record.getBorrowPurpose().isEmpty()) {
            errors.add("借用用途不能为空");
        } else if (record.getBorrowPurpose().length() > 120) {
            errors.add("借用用途不能超过120个字符");
        }
        if (record.getExpectedBorrowTime() == null) {
            errors.add("预计借用时间不能为空");
        } else if (record.getExpectedBorrowTime().isBefore(LocalDateTime.now())) {
            errors.add("预计借用时间不能早于当前时间");
        }
        return errors;
    }

    private void normalize(BorrowRecord record) {
        record.setEquipmentName(trim(record.getEquipmentName()));
        record.setBorrowerName(trim(record.getBorrowerName()));
        record.setBorrowPurpose(trim(record.getBorrowPurpose()));
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
