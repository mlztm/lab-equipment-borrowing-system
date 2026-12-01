# 实验四 AI 辅助编程与审查记录

## 工具

- 工具名称与版本：Codex 0.171.0-alpha.13.2
- 模型标识：GPT-5
- 使用方式：对话式代码生成、报错解释、SQL 生成和 JSP 片段生成
- 固定技术基线：JavaEE8、`javax.*`、Tomcat9、JDK8、Maven3.9+、MySQL8

## 能力测试与关键对话

### 1. 代码生成

Prompt 摘要：为实验室设备借用记录生成新增 Servlet，使用 JavaEE8 和 Tomcat9。

AI 初稿特征：使用 `@WebServlet`，但 import 写成 `jakarta.servlet.*`，依赖建议使用 Servlet API 6。

人工处理：拒绝 `jakarta.servlet.*` 与 Servlet API 6，改为：

```java
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
```

理由：JavaEE8 运行在 Tomcat9 上使用 `javax.servlet.*`；`jakarta.*` 属于 Jakarta EE 9+，与本课程基线冲突。

运行验证：Maven 构建通过，WAR 部署到 Tomcat9 后可完成新增并跳回列表。

### 2. 报错解释

Prompt 摘要：解释 `package javax.servlet does not exist`。

AI 建议：将依赖升级到 `jakarta.servlet-api` 并换用 Tomcat10。

人工处理：拒绝升级，检查到 Maven 依赖缺少 `javax.servlet-api:4.0.1`，补回 `scope=provided`。

理由：报错是编译依赖缺失，不是必须迁移到 Jakarta EE；升级会破坏固定技术栈。

运行验证：执行 `mvn clean package`，编译错误消失并生成 WAR。

### 3. SQL 生成

Prompt 摘要：为借用记录生成 MySQL8 表和两条测试数据。

人工处理：保留主键、四个业务字段和创建时间；显式指定 `utf8mb4`，并将测试时间改为晚于当前时间。

采纳说明：SQL 使用 `PreparedStatement` 写入业务数据，不把用户输入直接拼接到 SQL 中。

运行验证：DDL 在 MySQL8 执行成功，列表读取到测试记录。

### 4. JSP 片段生成

Prompt 摘要：生成借用记录列表的 JSTL 循环与空数据分支。

人工处理：采用 `c:choose`、`c:forEach`、`c:out`，并对用户输入使用 `<c:out>` 转义。

运行验证：列表页、空数据提示和新增后刷新均正常显示。

## 代码审查记录

| 位置 | AI 原始建议 | 审查发现 | 人工处置 | 依据 |
| --- | --- | --- | --- | --- |
| Servlet import | 使用 `jakarta.servlet.*` | 与 JavaEE8/Tomcat9 基线冲突 | 改为 `javax.servlet.*` | Tomcat9 使用 Servlet 4.0 API |
| DAO 查询 | 使用 `SELECT *` 后按列号读取 | 字段顺序变化会导致映射错误 | 改为显式列名并按列名读取 | 提高可维护性，降低字段调整风险 |
| JDBC 资源 | 在方法末尾逐个 `close()` | 异常时可能漏关资源 | 使用 try-with-resources | Connector/J 8.3.0 与 JDK8 支持 |

## 技术栈冲突汇总

| AI 建议内容 | 冲突点 | 处置 | 验证结果 |
| --- | --- | --- | --- |
| 使用 `jakarta.servlet.*` | 课程固定为 JavaEE8 `javax.*` | 拒绝并改回 `javax.*` | Tomcat9 启动、登录和新增均通过 |
| 升级到 Tomcat10+ | 课程明确禁止 Tomcat10+ | 保留 Tomcat9 | WAR 可部署到 Tomcat9.0.124 |
| 改用 Spring Boot 3 | 会引入 Jakarta EE 9+，偏离 Servlet/JSP 分层实验 | 拒绝，保留原生 Servlet/JSP | Maven 构建和页面访问正常 |
