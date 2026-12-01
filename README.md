# 校园实验室设备借用系统

本工程延续实验三的借用记录列表与新增功能，作为实验四的个人项目初始 MVP。实验四只完成一个核心实体的查询与新增，不包含归还、审批、逾期提醒等后续业务。

## 技术基线

- JavaEE 8 / `javax.servlet.*` / JSTL 1.2
- JDK 8
- Tomcat 9
- Maven 3.9+
- MySQL 8
- MySQL Connector/J 8.3.0
- 持久层：JDBC + `PreparedStatement`

项目没有使用 `jakarta.*`、Tomcat 10+、Spring Boot 3 或 Jakarta EE 9+。

## 实验四范围

- 核心实体：借用记录 `BorrowRecord`
- 已实现：借用记录列表查询、新增借用记录
- 沿用：登录会话、Filter 拦截、JSTL/EL 视图和 DAO/Service/Servlet 分层
- 未实现：设备管理、归还、审批、逾期提醒等后续功能

AI 提示、人工审查与技术栈冲突记录见 `docs/lab4-ai-review.md`，正式选题见 `docs/project-selection.md`。

## 数据库

使用 MySQL 8 执行：

```text
mysql -uroot -p < database/init.sql
```

连接配置位于 `src/main/resources/db.properties`。

## 构建与本地验证

```text
mvn clean package
copy target\lab4-ai-mvp.war <TOMCAT_HOME>\webapps\
```

部署到 Tomcat 9 后访问：

```text
http://127.0.0.1:8080/lab4-ai-mvp/login
```

实验账号：`admin`

实验密码：`Admin@123`
