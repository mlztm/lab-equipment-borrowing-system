package com.example.lab2.dao;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class DbUtil {
    private static final Properties PROPERTIES = new Properties();

    static {
        try (InputStream input = DbUtil.class.getClassLoader()
                .getResourceAsStream("db.properties")) {
            if (input == null) {
                throw new IllegalStateException("未找到数据库配置文件 db.properties");
            }
            PROPERTIES.load(input);
            Class.forName(PROPERTIES.getProperty("jdbc.driver"));
        } catch (IOException | ClassNotFoundException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private DbUtil() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                PROPERTIES.getProperty("jdbc.url"),
                PROPERTIES.getProperty("jdbc.username"),
                PROPERTIES.getProperty("jdbc.password")
        );
    }
}
