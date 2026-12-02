# 校园实验室设备借用系统（JavaEE8 课程项目）

个人项目选题：**校园实验室设备借用**（设备台账 / 借用申请 / 审批借出 / 归还入库 / 操作留痕）。

- 技术栈：**JavaEE8（`javax.*`）+ Servlet 4.0 + JSP 2.3 / JSTL 1.2 + Tomcat 9 + JDK 8 + Maven + MySQL 8**
- 未使用 JakartaEE9，未使用 Tomcat 10+，仓库内无 `jakarta.*` 包名
- 部署入口见 [DEPLOY.md](DEPLOY.md)

## 已实现的核心业务闭环与业务规则

1. **核心业务闭环**：登录 → 设备清单 → 提交借用申请 → 教师审批 → 确认借出 → 学生看到状态 → 归还入库。
2. **真实业务规则**（不是纯 CRUD）：
   - 借用开始日期不得早于今天；归还日期须晚于开始日期，单次最长 30 天；
   - 维修中 / 已借完设备不可申请，申请数量不得超过可借数量；
   - **审批通过时才扣减库存**，扣减后设备状态由数量派生（可借用 → 库存紧张 → 已借完），即"设备借出后状态变为不可预约"；
   - 同一申请只能审批一次（SQL 带前置状态条件）；
   - 归还后库存加回并重新派生状态；
   - 学生只能看自己的申请，审批/借出/归还仅限教师与管理员。
3. **并发与一致性**：`tb_equipment.version` 乐观锁；审批、归还都在同一 `Connection` 事务内完成"改状态 + 改库存 + 写日志"。
4. **可部署性**：数据库参数全部外部化（`-Dlab.db.*` / `LAB_DB_*`），代码中无口令字面量；提供 `/health` 健康检查。

## 目录结构

```
lab7-deploy/
├── pom.xml
├── Dockerfile                  # 多阶段构建，运行阶段基于 tomcat:9.0-jdk8-temurin
├── docker-compose.yml          # MySQL 8 + 应用一键启动
├── .env.example
├── DEPLOY.md                   # 从零部署手册
├── db/
│   ├── 01-schema.sql           # 建库建表
│   └── 02-data.sql             # 测试数据（口令为 SHA-256 摘要）
└── src/main/
    ├── java/com/example/lab5/
    │   ├── model/              # Equipment / BorrowRequest / User / 三个枚举
    │   ├── dao/                # JdbcTemplate / DBUtil / 各实体 DAO
    │   ├── service/            # BorrowService（业务规则+事务）、AuthService、PasswordDigest
    │   ├── filter/             # EncodingFilter
    │   └── web/                # BaseServlet、Login/Logout、Equipment、BorrowApply、BorrowList、Approval、Health
    └── webapp/
        ├── css/style.css
        └── WEB-INF/
            ├── web.xml
            └── views/          # login / equipment-list / borrow-list / error
```

## 请求路径

`浏览器 → EncodingFilter(/*) → BaseServlet(登录校验、异常分流) → 具体 Servlet → Service(业务规则+事务) → DAO(JdbcTemplate) → MySQL → JSP(JSTL/EL)`

## 本地开发启动方式

环境要求：**JDK 8、Maven 3.8+、Tomcat 9.x（不可 10+）、MySQL 8.0**。仓库为本机实测版本：JDK 1.8.0_341、Maven 3.9.6、Tomcat 9.0.118、MySQL 8.4.9。

1. 初始化数据库（建库 `lab7_equipment` + 建表 + 初始数据）：

```bash
mysql -uroot -p --default-character-set=utf8mb4 < db/01-schema.sql
mysql -uroot -p --default-character-set=utf8mb4 < db/02-data.sql
```

2. 配置数据库连接。复制模板并填入真实口令（`conf/lab.properties` 已被 `.gitignore` 排除）：

```bash
cp conf/lab.properties.example conf/lab.properties
```

3. 构建：

```bash
mvn clean package
```

4. 部署到 Tomcat 9（把 WAR 放入 `webapps`），并让应用读到配置。推荐用绝对路径指定，避免相对路径按 Tomcat 工作目录解析而读不到：

```bash
# bin/setenv.bat（Windows）
set "CATALINA_OPTS=%CATALINA_OPTS% -Dlab.db.config=D:\path\to\lab7-deploy\conf\lab.properties"
```

5. 启动并访问：

```bash
%CATALINA_HOME%\bin\startup.bat
```

```text
http://127.0.0.1:8080/lab7-deploy/login
```

6. 验证：访问 `http://127.0.0.1:8080/lab7-deploy/health`，应返回 `status=UP`、`database=UP`，且 `configSource` 指向你第 2 步写的配置文件。默认账号 `admin/admin123`、`teacher/123456`、`student/123456`。

完整部署与故障排查（含 Docker Compose 方式）见 [DEPLOY.md](DEPLOY.md)。

## 配对部署验证

本项目已由搭档 **尚鼎力** 在其独立环境中完成部署，并跑通核心业务流程。

| 项目 | 内容 |
|---|---|
| 搭档 | 尚鼎力（GitHub：`Kokoro9994ever`） |
| 搭档项目 | 游戏角色数值与成长配置管理系统 |
| 部署环境 | Windows 11、JDK 1.8.0_504、Maven 3.10.0、Tomcat 9.0.123 |
| 部署方式 | 独立 `CATALINA_BASE`、独立数据目录与端口，未与搭档自身项目混跑 |
| 访问地址 | `http://127.0.0.1:18090/lab-equipment-borrowing-system/login.action` |
| 验证结论 | 构建成功、`verify.ps1` 通过；学生申请 → 管理员审批 → 借出 → 学生归还全流程通过，示波器库存 8→7→8 |
| 部署记录 | 搭档仓库 `docs/PAIRING.md`“2026-12-02：在本机独立部署搭档项目”一节 |
| 文档评分 | 搭档对本文档可复现性评分 3/5，主要意见是缺少独立 Tomcat 实例的完整启动步骤，已在 [DEPLOY.md](DEPLOY.md) 补齐 |

反向验证：本人已在本地独立部署搭档的 `game-growth-system` 项目，记录见实验六报告。
