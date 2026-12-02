package com.example.lab5.dao;

import com.example.lab5.model.User;
import com.example.lab5.model.UserRole;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class UserDAO {

    private static final RowMapper<User> MAPPER = new RowMapper<User>() {
        @Override
        public User map(ResultSet rs) throws SQLException {
            User u = new User();
            u.setId(rs.getLong("id"));
            u.setUsername(rs.getString("username"));
            u.setPasswordHash(rs.getString("password_hash"));
            u.setDisplayName(rs.getString("display_name"));
            u.setRole(UserRole.valueOf(rs.getString("role")));
            u.setStudentNo(rs.getString("student_no"));
            return u;
        }
    };

    public User findByUsername(Connection conn, String username) throws SQLException {
        return JdbcTemplate.queryOne(conn,
                "SELECT * FROM tb_user WHERE username = ?", MAPPER, username);
    }
}
