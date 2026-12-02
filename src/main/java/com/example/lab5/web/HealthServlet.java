package com.example.lab5.web;

import com.example.lab5.dao.DBUtil;
import com.example.lab5.listener.StartupCheckListener;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Properties;
import java.util.TimeZone;

/**
 * 部署后验证入口 /health。Docker HEALTHCHECK、部署脚本、systemd 都读这一页。
 *
 * 【实验七加固点 2】从"只回一句 UP/DOWN"升级为部署自检页：
 *   - checks 逐项列出 启动自检 / 配置 / JDBC / 四张关键表，任一项失败返回 503 并给出人话原因；
 *   - configSource：这个进程到底读的是哪份配置；
 *   - build：WAR 构建时间戳，确认线上跑的是不是最近这次构建；
 *   - startedAt / uptime：是否刚重启过，重启后仍 UP 才算"能自愈"；
 *   - ?format=text：纯文本输出，ssh 里 curl 直接看更省事。
 *
 * 踩过的坑（实验五遗留）：最初只捕获 SQLException，而"环境变量未注入"抛的是
 * IllegalStateException，结果健康检查本身 500、页面上一句提示都没有。
 * 现在统一捕获 Throwable，并把根因写进响应。
 */
public class HealthServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final LocalDateTime STARTED_AT = LocalDateTime.now();
    private static final String[] REQUIRED_TABLES = {"tb_user", "tb_equipment", "tb_borrow_request", "tb_operation_log"};
    private static volatile Properties buildProps;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        boolean asText = "text".equalsIgnoreCase(req.getParameter("format"));
        long started = System.currentTimeMillis();
        List<String[]> checks = new ArrayList<String[]>();
        String failure = null;

        Object startupError = getServletContext().getAttribute(StartupCheckListener.ATTR_ERROR);
        if (startupError != null) {
            checks.add(new String[]{"startup", "FAIL", String.valueOf(startupError)});
            failure = String.valueOf(startupError);
        } else {
            checks.add(new String[]{"startup", "OK", "配置校验与建表自检通过"});
        }

        List<String> problems = DBUtil.validate();
        if (failure != null) {
            checks.add(new String[]{"config", "SKIP", "启动自检已失败，见 startup 项"});
        } else if (problems.isEmpty()) {
            checks.add(new String[]{"config", "OK", "来源 " + DBUtil.getConfigSource()});
        } else {
            checks.add(new String[]{"config", "FAIL", join(problems)});
            failure = join(problems);
        }

        try (Connection conn = DBUtil.getConnection()) {
            checks.add(new String[]{"jdbc", "OK", DBUtil.getSafeUrl()});
            for (String table : REQUIRED_TABLES) {
                try (Statement st = conn.createStatement();
                     ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM " + table)) {
                    rs.next();
                    checks.add(new String[]{"table:" + table, "OK", rs.getLong(1) + " rows"});
                } catch (Exception e) {
                    checks.add(new String[]{"table:" + table, "FAIL", e.getMessage()});
                    if (failure == null) {
                        failure = "表 " + table + " 不可读：" + e.getMessage();
                    }
                }
            }
        } catch (Throwable e) {
            // 配置缺失抛 IllegalStateException、连不上抛 SQLException，统一兜住
            String msg = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
            checks.add(new String[]{"jdbc", "FAIL", msg});
            if (failure == null) {
                failure = "数据库连接失败：" + msg;
            }
        }

        boolean up = failure == null;
        long cost = System.currentTimeMillis() - started;
        resp.setCharacterEncoding("UTF-8");
        resp.setStatus(up ? HttpServletResponse.SC_OK : HttpServletResponse.SC_SERVICE_UNAVAILABLE);
        PrintWriter out = resp.getWriter();

        if (asText) {
            resp.setContentType("text/plain;charset=UTF-8");
            StringBuilder sb = new StringBuilder();
            sb.append("status=").append(up ? "UP" : "DOWN").append('\n');
            sb.append("configSource=").append(DBUtil.getConfigSource()).append('\n');
            sb.append("build=").append(buildInfo()).append('\n');
            sb.append("startedAt=").append(STARTED_AT.format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")))
                    .append("  uptime=").append(uptime()).append('\n');
            sb.append("costMs=").append(cost).append('\n');
            for (String[] c : checks) {
                sb.append(c[0]).append("  ").append(c[1]).append("  ").append(c[2]).append('\n');
            }
            if (!up) {
                sb.append("reason=").append(failure).append('\n');
            }
            out.print(sb.toString());
            return;
        }

        resp.setContentType("application/json;charset=UTF-8");
        StringBuilder json = new StringBuilder(512);
        json.append("{\"status\":\"").append(up ? "UP" : "DOWN").append('"');
        json.append(",\"database\":\"").append(up ? "UP" : "DOWN").append('"');
        json.append(",\"configSource\":").append(quote(DBUtil.getConfigSource()));
        json.append(",\"jdbcUrl\":").append(quote(DBUtil.getSafeUrl()));
        json.append(",\"build\":").append(quote(buildInfo()));
        json.append(",\"startedAt\":").append(quote(STARTED_AT.format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))));
        json.append(",\"uptime\":").append(quote(uptime()));
        json.append(",\"costMs\":").append(cost);
        json.append(",\"checks\":[");
        for (int i = 0; i < checks.size(); i++) {
            String[] c = checks.get(i);
            if (i > 0) {
                json.append(',');
            }
            json.append("{\"name\":").append(quote(c[0]))
                    .append(",\"result\":").append(quote(c[1]))
                    .append(",\"detail\":").append(quote(c[2])).append('}');
        }
        json.append(']');
        if (!up) {
            json.append(",\"detail\":").append(quote(failure));
        }
        json.append('}');
        out.print(json.toString());
    }

    private Properties buildProperties() {
        if (buildProps != null) {
            return buildProps;
        }
        Properties props = new Properties();
        InputStream in = getServletContext().getResourceAsStream("/WEB-INF/classes/build.properties");
        if (in == null) {
            System.err.println("[Health] 未找到 WEB-INF/classes/build.properties，构建信息不可用");
        } else {
            try {
                props.load(in);
                in.close();
            } catch (IOException e) {
                System.err.println("[Health] 读取 build.properties 失败: " + e.getMessage());
            }
        }
        buildProps = props;
        return props;
    }

    private String buildInfo() {
        return buildProperties().getProperty("build.version", "unknown") + "@" + buildTime();
    }

    /** build.properties 里的时间戳由 Maven 以 UTC 写入（结尾带 Z），这里换算成本地时间显示。 */
    private String buildTime() {
        String raw = buildProperties().getProperty("build.time", "unknown");
        try {
            SimpleDateFormat utc = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'");
            utc.setTimeZone(TimeZone.getTimeZone("UTC"));
            Date d = utc.parse(raw);
            SimpleDateFormat local = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            local.setTimeZone(TimeZone.getTimeZone("GMT+8"));
            return local.format(d);
        } catch (Exception e) {
            return raw;
        }
    }

    private String uptime() {
        long s = Duration.between(STARTED_AT, LocalDateTime.now()).getSeconds();
        return String.format("%dh%02dm%02ds", s / 3600, (s % 3600) / 60, s % 60);
    }

    private String join(List<String> items) {
        StringBuilder sb = new StringBuilder();
        for (String s : items) {
            if (sb.length() > 0) {
                sb.append("；");
            }
            sb.append(s);
        }
        return sb.toString();
    }

    private String quote(String s) {
        return s == null ? "\"\"" : "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
    }
}
