package com.example.lab2.dao;

import com.example.lab2.model.BorrowRecord;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class JdbcBorrowDao implements BorrowDao {
    private static final String FIND_ALL_SQL =
            "SELECT id, equipment_name, borrower_name, borrow_purpose, " +
            "expected_borrow_time, created_at " +
            "FROM lab_borrow_record ORDER BY created_at DESC, id DESC";

    private static final String INSERT_SQL =
            "INSERT INTO lab_borrow_record " +
            "(equipment_name, borrower_name, borrow_purpose, expected_borrow_time) " +
            "VALUES (?, ?, ?, ?)";

    @Override
    public List<BorrowRecord> findAll() {
        List<BorrowRecord> records = new ArrayList<>();
        try (Connection connection = DbUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(FIND_ALL_SQL);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                records.add(mapRow(resultSet));
            }
            return records;
        } catch (SQLException exception) {
            throw new DaoException("查询借用记录失败", exception);
        }
    }

    @Override
    public long insert(BorrowRecord record) {
        try (Connection connection = DbUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, record.getEquipmentName());
            statement.setString(2, record.getBorrowerName());
            statement.setString(3, record.getBorrowPurpose());
            statement.setTimestamp(4, Timestamp.valueOf(record.getExpectedBorrowTime()));

            int affectedRows = statement.executeUpdate();
            if (affectedRows != 1) {
                throw new DaoException("新增借用记录失败，受影响行数=" + affectedRows);
            }
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
            }
            throw new DaoException("新增成功但未返回主键");
        } catch (SQLException exception) {
            throw new DaoException("保存借用记录失败", exception);
        }
    }

    private BorrowRecord mapRow(ResultSet resultSet) throws SQLException {
        BorrowRecord record = new BorrowRecord();
        record.setId(resultSet.getLong("id"));
        record.setEquipmentName(resultSet.getString("equipment_name"));
        record.setBorrowerName(resultSet.getString("borrower_name"));
        record.setBorrowPurpose(resultSet.getString("borrow_purpose"));

        Timestamp expectedTime = resultSet.getTimestamp("expected_borrow_time");
        if (expectedTime != null) {
            record.setExpectedBorrowTime(expectedTime.toLocalDateTime());
        }
        Timestamp createdTime = resultSet.getTimestamp("created_at");
        if (createdTime != null) {
            record.setCreatedAt(createdTime.toLocalDateTime());
        }
        return record;
    }
}
