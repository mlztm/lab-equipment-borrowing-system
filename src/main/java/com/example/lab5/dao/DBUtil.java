package com.example.lab5.dao;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/**
 * 数据库连接工具。
 *
 * 【实验七加固点 1】连接参数从"只有环境变量"升级为"配置文件 + 环境变量"两层，
 * 代码里依然没有任何口令字面量，但运维只需改一个 properties 文件，不必再改 setenv.sh。
 *
 * 解析优先级（高 → 低）：
 *   1. -Dlab.db.config=... 或 LAB_DB_CONFIG 指定的外部配置文件
 *   2. 工作目录下的 conf/lab.properties（仓库只提交 .example 模板）
 *   3. JVM 系统属性 -Dlab.db.url / lab.db.user / lab.db.password / lab.db.driver
 *   4. 环境变量 LAB_DB_URL / LAB_DB_USER / LAB_DB_PASSWORD / LAB_DB_DRIVER
 *   5. H2 文件库缺省值（仅本地演示）
 *
 * 参数仍然"用到时才解析"：如果类初始化阶段就抛异常，容器会把整个应用标记为启动失败，
 * /health 连报错的机会都没有；懒加载后数据库连不上时，健康检查能正常返回 DOWN 与原因。
 */
public final class DBUtil {

    private static final String DEFAULT_URL =
            "jdbc:h2:file:./data/lab-equipment-db;MODE=MySQL;DATABASE_TO_UPPER=false";
    private static final String DEFAULT_PATH = "conf/lab.properties";

    private static Properties fileProps;
    private static String configPath;
    private static boolean loaded = false;

    private DBUtil() {
    }

    public static Connection getConnection() throws SQLException {
        String driver = value("lab.db.driver", "LAB_DB_DRIVER", defaultDriver());
        try {
            Class.forName(driver);
        } catch (ClassNotFoundException e) {
            throw new SQLException("JDBC 驱动未找到: " + driver
                    + "（检查 WEB-INF/lib 或 conf/lab.properties 的 lab.db.driver）", e);
        }
        return DriverManager.getConnection(
                value("lab.db.url", "LAB_DB_URL", DEFAULT_URL),
                value("lab.db.user", "LAB_DB_USER", isMysql() ? "lab_user" : "sa"),
                value("lab.db.password", "LAB_DB_PASSWORD", isMysql() ? null : ""));
    }

    /** 只暴露主机与库名，供健康检查页面展示，不含账号口令。 */
    public static String getSafeUrl() {
        String url;
        try {
            url = value("lab.db.url", "LAB_DB_URL", DEFAULT_URL);
        } catch (RuntimeException e) {
            return "未配置";
        }
        int idx = url.indexOf('?');
        return idx > 0 ? url.substring(0, idx) : url;
    }

    /** 这个进程实际读的是哪份配置，部署排查时第一眼要看的就是它。 */
    public static String getConfigSource() {
        load();
        if (fileProps.containsKey("lab.db.url")) {
            return "file:" + new File(configPath).getAbsolutePath();
        }
        if (nonBlank(System.getProperty("lab.db.url"))) {
            return "system-property";
        }
        if (nonBlank(System.getenv("LAB_DB_URL"))) {
            return "environment";
        }
        return "default(H2)";
    }

    /**
     * 启动自检用：返回配置缺项。空列表表示参数齐备、可尝试连接。
     * MySQL 模式下口令为空会被判为配置错误——空口令既连不上库，也容易让人误判成别的问题。
     */
    public static List<String> validate() {
        load();
        List<String> problems = new ArrayList<String>();
        if (!nonBlank(value("lab.db.url", "LAB_DB_URL", null))) {
            problems.add("lab.db.url 未配置");
        }
        if (!nonBlank(value("lab.db.driver", "LAB_DB_DRIVER", defaultDriver()))) {
            problems.add("lab.db.driver 未配置");
        }
        if (isMysql()) {
            if (!nonBlank(value("lab.db.user", "LAB_DB_USER", null))) {
                problems.add("MySQL 模式下 lab.db.user 未配置");
            }
            if (!nonBlank(value("lab.db.password", "LAB_DB_PASSWORD", null))) {
                problems.add("MySQL 模式下 lab.db.password 未配置（禁止空口令连接）");
            }
        }
        return problems;
    }

    public static void close(AutoCloseable... resources) {
        for (AutoCloseable r : resources) {
            if (r == null) {
                continue;
            }
            try {
                r.close();
            } catch (Exception ignored) {
                // 关闭失败不影响主流程
            }
        }
    }

    // ------------------------------------------------------------------

    private static boolean isMysql() {
        String url = value("lab.db.url", "LAB_DB_URL", DEFAULT_URL);
        return url != null && url.startsWith("jdbc:mysql:");
    }

    private static String defaultDriver() {
        return isMysql() ? "com.mysql.cj.jdbc.Driver" : "org.h2.Driver";
    }

    private static String value(String propertyName, String environmentName, String defaultValue) {
        load();
        String value = fileProps.getProperty(propertyName);
        if (!nonBlank(value)) {
            value = System.getProperty(propertyName);
        }
        if (!nonBlank(value)) {
            value = System.getenv(environmentName);
        }
        return nonBlank(value) ? value.trim() : defaultValue;
    }

    private static synchronized void load() {
        if (loaded) {
            return;
        }
        loaded = true;
        fileProps = new Properties();
        configPath = firstNonBlank(
                System.getProperty("lab.db.config"),
                System.getenv("LAB_DB_CONFIG"),
                DEFAULT_PATH);
        if (configPath == null) {
            return;
        }
        File file = new File(configPath);
        if (!file.isFile()) {
            return;
        }
        try (InputStream in = new FileInputStream(file)) {
            fileProps.load(new InputStreamReader(in, StandardCharsets.UTF_8));
            // Properties.load 会把 "key=" 当作"未设置"直接丢掉，
            // 于是"MySQL 模式却忘了填口令"会悄悄退回 H2，看着能跑、其实连错了库。
            // 这里补一遍宽松扫描：只要出现 lab.db.password= 这一行（哪怕值为空），
            // 就显式登记为空串，交给 validate() 判成配置错误。
            for (String line : Files.readAllLines(file.toPath(), StandardCharsets.UTF_8)) {
                String t = line.trim();
                if (t.startsWith("lab.db.password=") && !fileProps.containsKey("lab.db.password")) {
                    fileProps.setProperty("lab.db.password", t.substring("lab.db.password=".length()).trim());
                }
            }
        } catch (IOException e) {
            System.err.println("[DBUtil] 读取配置文件失败 " + file.getAbsolutePath() + " -> " + e.getMessage());
        }
    }

    private static boolean nonBlank(String s) {
        return s != null && !s.trim().isEmpty();
    }

    private static String firstNonBlank(String... values) {
        for (String v : values) {
            if (nonBlank(v)) {
                return v.trim();
            }
        }
        return null;
    }
}
