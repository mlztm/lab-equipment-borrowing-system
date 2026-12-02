package com.example.lab5.listener;

import com.example.lab5.dao.DBUtil;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.List;

/**
 * 【实验七加固点 2】启动自检。
 *
 * 这里的取舍值得记一笔：数据库不通时"让容器启动失败"看着严格，实际更糟——
 * 应用不会部署，/health 也打不开，运维只能翻 catalina 日志。
 * 所以改成"降级启动"：把失败结论写进 ServletContext，由 /health 原样读出来返回 503，
 * 页面统一提示"系统初始化异常"。这样自检入口本身永远可达。
 */
public class StartupCheckListener implements ServletContextListener {

    private static final String[] REQUIRED_TABLES = {"tb_user", "tb_equipment", "tb_borrow_request", "tb_operation_log"};
    public static final String ATTR_ERROR = "LAB_STARTUP_ERROR";
    public static final String ATTR_TABLES = "LAB_STARTUP_TABLES";

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        StringBuilder tables = new StringBuilder();
        List<String> problems = DBUtil.validate();
        System.out.println("[StartupCheck] 配置来源=" + DBUtil.getConfigSource()
                + "  url=" + DBUtil.getSafeUrl() + "  配置问题=" + problems);
        if (!problems.isEmpty()) {
            markDown(sce, "数据库配置不完整：" + problems
                    + "；请检查 conf/lab.properties 或 LAB_DB_* 环境变量（模板 conf/lab.properties.example）");
            return;
        }
        try (Connection conn = DBUtil.getConnection()) {
            for (String table : REQUIRED_TABLES) {
                try (Statement st = conn.createStatement();
                     ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM " + table)) {
                    rs.next();
                    tables.append(table).append('=').append(rs.getLong(1)).append(' ');
                } catch (Exception e) {
                    markDown(sce, "表 " + table + " 不可读：" + e.getMessage());
                    return;
                }
            }
            sce.getServletContext().setAttribute(ATTR_TABLES, tables.toString().trim());
            System.out.println("[StartupCheck] 通过，表行数 " + tables.toString().trim());
        } catch (Exception e) {
            markDown(sce, "数据库连接失败：" + rootMessage(e));
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
    }

    private void markDown(ServletContextEvent sce, String reason) {
        System.err.println("[StartupCheck] 应用以降级方式启动 -> " + reason);
        sce.getServletContext().setAttribute(ATTR_ERROR, reason);
    }

    private String rootMessage(Throwable e) {
        Throwable t = e;
        while (t.getCause() != null && t.getCause() != t) {
            t = t.getCause();
        }
        return t.getMessage() == null ? t.getClass().getName() : t.getMessage();
    }
}
