package com.example.lab5.dao;

import com.example.lab5.model.Equipment;
import com.example.lab5.model.EquipmentStatus;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class EquipmentDAO {

    private static final RowMapper<Equipment> MAPPER = new RowMapper<Equipment>() {
        @Override
        public Equipment map(ResultSet rs) throws SQLException {
            Equipment e = new Equipment();
            e.setId(rs.getLong("id"));
            e.setName(rs.getString("name"));
            e.setCategory(rs.getString("category"));
            e.setLabRoom(rs.getString("lab_room"));
            e.setTotalQuantity(rs.getInt("total_quantity"));
            e.setAvailableQuantity(rs.getInt("available_quantity"));
            e.setStatus(EquipmentStatus.valueOf(rs.getString("status")));
            e.setVersion(rs.getInt("version"));
            e.setCreateTime(rs.getTimestamp("create_time"));
            return e;
        }
    };

    public List<Equipment> findAll(Connection conn, String keyword) throws SQLException {
        String base = "SELECT * FROM tb_equipment ";
        if (keyword == null || keyword.trim().isEmpty()) {
            return JdbcTemplate.query(conn, base + "ORDER BY id", MAPPER);
        }
        String like = "%" + keyword.trim() + "%";
        return JdbcTemplate.query(conn,
                base + "WHERE name LIKE ? OR category LIKE ? OR lab_room LIKE ? ORDER BY id",
                MAPPER, like, like, like);
    }

    public Equipment findById(Connection conn, Long id) throws SQLException {
        return JdbcTemplate.queryOne(conn, "SELECT * FROM tb_equipment WHERE id = ?", MAPPER, id);
    }

    /**
     * 只允许在可借状态且库存足够时扣减，并在 SQL 里用乐观锁版本号兜底。
     * 返回受影响行数：0 表示被别人抢先改了，Service 会据此回滚。
     */
    public int decreaseAvailable(Connection conn, Long id, int quantity, int version) throws SQLException {
        return JdbcTemplate.update(conn,
                "UPDATE tb_equipment SET available_quantity = available_quantity - ?, "
                        + "version = version + 1 WHERE id = ? AND version = ? "
                        + "AND available_quantity >= ?",
                quantity, id, version, quantity);
    }

    public int increaseAvailable(Connection conn, Long id, int quantity) throws SQLException {
        return JdbcTemplate.update(conn,
                "UPDATE tb_equipment SET available_quantity = available_quantity + ?, "
                        + "version = version + 1 WHERE id = ? AND available_quantity + ? <= total_quantity",
                quantity, id, quantity);
    }

    public int updateStatus(Connection conn, Long id, EquipmentStatus status) throws SQLException {
        return JdbcTemplate.update(conn,
                "UPDATE tb_equipment SET status = ? WHERE id = ?", status.name(), id);
    }
}
