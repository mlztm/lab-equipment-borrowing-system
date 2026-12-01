package com.example.lab2.dao;

import com.example.lab2.model.BorrowRecord;

import java.util.List;

public interface BorrowDao {
    List<BorrowRecord> findAll();

    long insert(BorrowRecord record);
}
