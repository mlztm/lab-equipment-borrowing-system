package com.example.lab5.dao;

import com.example.lab5.model.OperationLog;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class OperationLogDAO {

    private static final RowMapper<OperationLog> MAPPER = new RowMapper<OperationLog>() {
        @Override
        public OperationLog map(ResultSet rs) throws SQLException {
            OperationLog l = new OperationLog();
            l.setId(rs.getLong("id"));
            l.setAction(rs.getString("action"));
            l.setOperator(rs.getString("operator"));
            l.setTargetType(rs.getString("target_type"));
            l.setTargetId(rs.getObject("target_id") == null ? null : rs.getLong("target_id"));
            l.setDetail(rs.getString("detail"));
            l.setCreateTime(rs.getTimestamp("create_time"));
            return l;
        }
    };

    public long insert(Connection conn, OperationLog log) throws SQLException {
        return JdbcTemplate.insert(conn,
                "INSERT INTO tb_operation_log (action, operator, target_type, target_id, detail) "
                        + "VALUES (?, ?, ?, ?, ?)",
                log.getAction(), log.getOperator(), log.getTargetType(), log.getTargetId(), log.getDetail());
    }

    public List<OperationLog> findLatest(Connection conn, int limit) throws SQLException {
        return JdbcTemplate.query(conn,
                "SELECT * FROM tb_operation_log ORDER BY id DESC LIMIT ?", MAPPER, limit);
    }
}
