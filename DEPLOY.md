# DEPLOY.md — 校园实验室设备借用系统

本文档假定读者**没有参与本项目开发**，按顺序执行即可从零跑起来。
技术基线：**JavaEE8（`javax.*`）+ Tomcat 9 + JDK 8 + Maven 3.8+ + MySQL 8**。
**不要**换成 Tomcat 10+ 或 JakartaEE9，会出现 `java.lang.ClassNotFoundException: javax.servlet.*`。

---

## 0. 环境前提

| 组件 | 版本要求 | 检查命令 | 本项目验证版本 |
|---|---|---|---|
| JDK | 8 | `java -version` | 1.8.0_341（本地）/ 1.8.0_514（云） |
| Maven | 3.8 或以上 | `mvn -v` | 3.9.6 |
| Tomcat | **9.x**（不可 10+） | 查看 `RELEASE-NOTES` 或 `bin/version.bat` | 9.0.118（本地）/ 9.0.124（云） |
| MySQL | 8.0 | `mysql --version` | 8.0.44（本地）/ 8.4.13（云） |
| Docker（可选） | Engine 24+ / Compose v2 | `docker version` | 部署方式三才需要 |

端口占用：应用默认 `8080`（本地手工部署时下文用 `8085`），MySQL `3306`。
先确认端口空闲，Windows 下可用：

```cmd
netstat -ano | findstr ":8080 :3306"
```

---

## 1. 获取代码

```bash
git clone <本仓库地址>
cd lab-equipment-borrowing-system/experiment-7/lab7-deploy
```

---

## 2. 初始化数据库

数据库连接信息**不写死在代码里**，全部由环境变量／JVM 参数注入。
建库脚本会自动创建库 `lab7_equipment`（utf8mb4）。

```bash
mysql -uroot -p --default-character-set=utf8mb4 < db/01-schema.sql
mysql -uroot -p --default-character-set=utf8mb4 < db/02-data.sql
```

验证（应看到 4 张表、4 个用户、6 台设备）：

```bash
mysql -uroot -p -e "USE lab7_equipment; SHOW TABLES; SELECT COUNT(*) FROM tb_equipment;"
```

> Windows 下 mysql 客户端路径示例：`C:\Users\<you>\apps\mysql-8.0.44-winx64\bin\mysql.exe`

---

## 3. 构建 WAR

```bash
mvn clean package -DskipTests
```

产物：`target/lab7-deploy.war`（约 4.3 MB）。
正常情况下最后会打印 `BUILD SUCCESS`。

WAR 内的 `WEB-INF/lib` 应包含（可用 `jar tf target/lab7-deploy.war | grep lib/` 检查）：

- `jstl-1.2.jar` —— Tomcat 不自带，必须随 WAR 发布
- `mysql-connector-j-8.0.33.jar` —— JDBC 驱动
- 不应出现 `commons-logging` 之类的冲突包

`javax.servlet-api` 是 `provided` scope，**不应**被打进 WAR。

---

## 4. 部署到 Tomcat 9

### 方式一：云服务器直接部署（本次实验采用，公网可访问）

适用：Ubuntu 20.04/22.04/24.04/26.04 云主机，有 root 权限，安全组已放通 22 与 8080。
本次实测环境：**Ubuntu 26.04.1 LTS，2 核 2G，公网 IP 8.136.145.223**。

**① 安装 JDK 8**

```bash
apt-get update
apt-get install -y openjdk-8-jdk-headless
java -version          # 期望 openjdk version "1.8.0_xxx"
```

**② 安装 Tomcat 9**

```bash
cd /opt
# 9.0.118 已从镜像站移除，用当前可用版本 9.0.124
curl -fsSL -o tomcat9.tar.gz \
  https://mirrors.aliyun.com/apache/tomcat/tomcat-9/v9.0.124/bin/apache-tomcat-9.0.124.tar.gz
tar xzf tomcat9.tar.gz && mv apache-tomcat-9.0.124 tomcat9 && rm -f tomcat9.tar.gz
/opt/tomcat9/bin/version.sh     # 期望 Server version: Apache Tomcat/9.0.124
```

**③ 安装 MySQL 8 并初始化**

```bash
apt-get install -y mysql-server
# Ubuntu 的 root 默认走 auth_socket，要改成密码登录
mysql -uroot -e "ALTER USER 'root'@'localhost' IDENTIFIED WITH caching_sha2_password BY '<你的密码>'; FLUSH PRIVILEGES;"
mysql -uroot -p'<你的密码>' --default-character-set=utf8mb4 < db/01-schema.sql
mysql -uroot -p'<你的密码>' --default-character-set=utf8mb4 < db/02-data.sql
mysql -uroot -p'<你的密码>' -e "USE lab7_equipment; SHOW TABLES;"
```

**④ 上传 WAR 并注入数据库参数**

```bash
scp target/lab7-deploy.war root@<公网IP>:/opt/tomcat9/webapps/

# 服务器上写 setenv.sh（Tomcat 启动时会自动 source）
cat > /opt/tomcat9/bin/setenv.sh <<'EOF'
#!/bin/sh
export JAVA_HOME=/usr/lib/jvm/java-8-openjdk-amd64
export LAB_DB_URL="jdbc:mysql://127.0.0.1:3306/lab7_equipment?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true"
export LAB_DB_USER=root
export LAB_DB_PASSWORD="<你的密码>"
export LAB_DB_DRIVER=com.mysql.cj.jdbc.Driver
export CATALINA_OPTS="$CATALINA_OPTS -Dfile.encoding=UTF-8"
EOF
chmod +x /opt/tomcat9/bin/setenv.sh
```

**⑤ 配置 systemd 开机自启**

```bash
cat > /etc/systemd/system/tomcat9.service <<'EOF'
[Unit]
Description=Apache Tomcat 9 (lab7-deploy)
After=network.target mysql.service

[Service]
Type=forking
User=root
Environment=JAVA_HOME=/usr/lib/jvm/java-8-openjdk-amd64
Environment=CATALINA_HOME=/opt/tomcat9
Environment=CATALINA_BASE=/opt/tomcat9
ExecStart=/opt/tomcat9/bin/startup.sh
ExecStop=/opt/tomcat9/bin/shutdown.sh
RemainAfterExit=yes
Restart=on-failure

[Install]
WantedBy=multi-user.target
EOF
systemctl daemon-reload && systemctl enable --now tomcat9
systemctl is-active mysql tomcat9     # 两个都应 active
```

**⑥ 验证**

```bash
curl http://127.0.0.1:8080/lab7-deploy/health
# {"status":"UP","database":"UP","detail":"ok","jdbcUrl":"jdbc:mysql://127.0.0.1:3306/lab7_equipment"}
```

浏览器打开 `http://<公网IP>:8080/lab7-deploy/login`。
**安全组入方向必须同时放通 22（SSH）和 8080（应用）**，否则公网访问会超时。

### 方式二：本机 Tomcat 9 手工部署

```cmd
set CATALINA_HOME=<你的 Tomcat 9 目录>
copy target\lab7-deploy.war %CATALINA_HOME%\webapps\
%CATALINA_HOME%\bin\startup.bat
```

### 方式三：Docker Compose（一键起 MySQL + 应用）

```bash
cp .env.example .env       # 修改 MYSQL_ROOT_PASSWORD
docker compose up -d --build
docker compose ps          # 两个容器都应为 healthy / running
```

> 注意：Dockerfile 里 WAR 以 `ROOT.war` 部署，所以容器方式访问路径是 `/`，不是 `/lab7-deploy`。
> Docker 依赖 WSL2 / Hyper-V，Windows 家庭版需先启用 `VirtualMachinePlatform` 并重启。

---

## 4.5 配置外置（部署加固）

数据库参数不再散落在代码和启动脚本里，统一走**配置文件 + 环境变量**两层，优先级从高到低：

| 顺序 | 来源 | 用法 |
|---|---|---|
| 1 | 外部配置文件 | `-Dlab.db.config=/path/lab.properties` 或环境变量 `LAB_DB_CONFIG` |
| 2 | `conf/lab.properties` | 仓库只提交模板 `conf/lab.properties.example`，真实文件被 `.gitignore` 排除 |
| 3 | JVM 参数 | `-Dlab.db.url / lab.db.user / lab.db.password / lab.db.driver` |
| 4 | 环境变量 | `LAB_DB_URL / LAB_DB_USER / LAB_DB_PASSWORD / LAB_DB_DRIVER` |
| 5 | 内置缺省 | H2 文件库 `./data/lab-equipment-db`（仅演示） |

```powershell
Copy-Item conf\lab.properties.example conf\lab.properties
# 修改 lab.db.* 后重启 Tomcat 即可，不必再改 setenv.sh
```

三条硬规则：

- `conf/lab.properties` 里的相对路径以 **Tomcat 进程工作目录** 为基准。推荐用 `-Dlab.db.config` 指向绝对路径，避免"明明写了配置却没读到"。
- **MySQL 模式下 `lab.db.password` 不允许为空**。空口令会让应用以降级方式启动、`/health` 返回 503，而不是静默用空口令去连库（这条是加固过程中真实踩到的，见 7.1 节）。
- 驱动类不再在类初始化阶段加载；驱动配错时应用仍能起来，`/health` 直接说明"JDBC 驱动未找到"。

## 4.6 部署后验证（/health 与 healthcheck.sh）

`/health` 已升级为部署自检页，除 `status` 外还输出：

| 字段 | 用途 |
|---|---|
| `configSource` | 这个进程实际读的是哪份配置（`file:...` / `environment` / `system-property` / `default(H2)`） |
| `build` | WAR 构建时间戳，确认线上跑的是不是最近这次构建 |
| `startedAt` / `uptime` | 是否刚重启过；重启后仍 UP 才算"能自愈" |
| `checks[]` | `startup` / `config` / `jdbc` / `tb_user` / `tb_equipment` / `tb_borrow_request` / `tb_operation_log` 逐项结论与行数 |
| `detail` / `reason` | 失败根因（人话），curl 与页面都能直接看到 |

```bash
curl http://127.0.0.1:8080/lab7-deploy/health             # JSON
curl http://127.0.0.1:8080/lab7-deploy/health?format=text # 纯文本，ssh 里更好读
```

一键验证（12 项，退出码 0/1，可挂到 CI 或 systemd `ExecStartPost`）：

```bash
./scripts/healthcheck.sh http://127.0.0.1:8080/lab7-deploy
```

## 5. 启动参数（数据库连接）

以下四个参数**必须**提供其一：JVM 系统属性（`-Dlab.db.xxx`）或环境变量（`LAB_DB_XXX`）。

| 参数 | 环境变量 | 示例值 |
|---|---|---|
| `lab.db.url` | `LAB_DB_URL` | `jdbc:mysql://127.0.0.1:3306/lab7_equipment?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true` |
| `lab.db.user` | `LAB_DB_USER` | `root` |
| `lab.db.password` | `LAB_DB_PASSWORD` | （部署时注入，不入库不入仓） |
| `lab.db.driver` | `LAB_DB_DRIVER` | `com.mysql.cj.jdbc.Driver` |

Windows 现场注入示例：

```cmd
set CATALINA_BASE=C:\lab7\runtime
set LAB_DB_URL=jdbc:mysql://127.0.0.1:3306/lab7_equipment?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true
set LAB_DB_USER=root
set LAB_DB_PASSWORD=你的密码
set LAB_DB_DRIVER=com.mysql.cj.jdbc.Driver
%CATALINA_HOME%\bin\startup.bat
```

Linux 下可写入 `setenv.sh`：

```bash
export LAB_DB_URL="jdbc:mysql://127.0.0.1:3306/lab7_equipment?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true"
export LAB_DB_USER=root
export LAB_DB_PASSWORD='你的密码'
export LAB_DB_DRIVER=com.mysql.cj.jdbc.Driver
```

---

## 6. 验证访问

1. 健康检查（应返回 `UP`，并带出去掉口令的 JDBC 地址）：

   ```bash
   curl http://localhost:8080/lab7-deploy/health
   # {"status":"UP","database":"UP","detail":"ok","jdbcUrl":"jdbc:mysql://127.0.0.1:3306/lab7_equipment"}
   ```

2. 浏览器打开 <http://localhost:8080/lab7-deploy/login>

3. 用演示账号登录并走完整闭环：

| 用户名 | 密码 | 角色 | 能做什么 |
|---|---|---|---|
| `student` | `123456` | 学生 | 浏览设备、提交申请、查看自己的申请 |
| `teacher` | `123456` | 教师 | 查看全部申请、批准/驳回、确认借出、归还入库 |
| `admin` | `admin123` | 管理员 | 同教师 |

闭环路径：`student 登录 → 设备清单 → 申请借用 → teacher 登录 → 批准 → 确认借出 → 学生看到"借用中" → 归还入库`。

4. 未登录直接访问 `/borrow/list` 应 **302 跳回登录页**，这是登录校验生效的标志。

---

## 7. 常见问题

### 7.1 访问页面 500，健康检查返回 503

先看 `/health` 的 `detail` 字段，它会直接说明卡在哪一步：

- `未配置数据库参数: -Dlab.db.driver 或环境变量 LAB_DB_DRIVER`
  → 第 5 节的环境变量没有注入到**启动 Tomcat 的那个进程**。常见错误是：
  在 A 窗口 set 了变量、在 B 窗口（或开机自启的服务）里启动 Tomcat。
- `Access denied for user 'root'@'localhost'`
  → 口令不对，或 MySQL 的 `caching_sha2_password` 与旧驱动不匹配；
  本项目使用 8.0.33 驱动，无需降级认证插件。
- `Communications link failure`
  → MySQL 未启动，或 `bind-address` 只监听了别的地址。
- `Unknown database 'lab7_equipment'`
  → 第 2 步的建库脚本没有执行成功。

### 7.2 `Address already in use: JVM_Bind`

**同一个 Tomcat 实例只允许一个关闭端口（默认 8005）。** 同时启动两个 Tomcat 时，
第二个会在 `Server.await` 处失败并整体退出，即使 HTTP 端口不同也会失败。

排查：

```cmd
netstat -ano | findstr ":8005 :8080"
```

两种处理：

- 关掉另一个 Tomcat；
- 或者修改 `conf/server.xml`：`<Server port="8005" ...>` 改成 `8105`，`<Connector port="8080" ...>` 改成 `8085`。

本实验就用第二种方式起了两个实例（8085 正式、8086 用于复现故障）。

### 7.3 页面中文乱码

- 确认 Tomcat 启动参数含 `-Dfile.encoding=UTF-8`；
- 确认数据库连接串含 `characterEncoding=UTF-8`；
- 本项目已由 `EncodingFilter`（映射 `/*`，链首）统一设置请求/响应编码，不要在 Servlet 里再各写一遍。

### 7.4 `java.lang.ClassNotFoundException: javax.servlet.http.HttpServlet`

Tomcat 10+ 已迁移到 `jakarta.*`。换回 **Tomcat 9.x**，不要通过改包名"修复"。

### 7.5 登录后回到登录页 / 会话丢失

检查浏览器是否禁用 Cookie；或 `conf/context.xml` 中 Cookie 策略是否被改动。
本项目登录成功后会 `session.invalidate()` 旧会话再建新会话（防会话固定），属正常行为。

### 7.6 Docker 里 MySQL 起来了但应用连不上

- `docker compose logs mysql` 看初始化脚本是否报错（脚本按文件名顺序执行，`01` 建表、`02` 灌数据）；
- 应用连接的 host 必须是服务名 `mysql`，不是 `127.0.0.1`；
- 初始化脚本只在数据卷**首次创建**时执行。要重来必须先 `docker compose down -v`（会删数据）。

---

## 7.1 故障分支速查（部署加固补充）

先跑一句 `curl -s <BASE>/health?format=text`，多数问题的根因写在 `reason` 里，不必先翻日志。

| 现象 | 判定依据 | 处置 |
|---|---|---|
| 应用起来了但页面提示"系统初始化异常" | `/health` 返回 503、`startup FAIL`、登录页红框同一句话 | 按 `reason` 修配置后**重启** Tomcat（`LAB_STARTUP_ERROR` 只在启动时采集） |
| `reason` = 数据库配置不完整（MySQL 模式下 lab.db.password 未配置） | `configSource` 指向 `conf/lab.properties` | 填口令；若本意是用 H2，改成模板里注释掉的 H2 三行 |
| `reason` = `Access denied for user 'x'@'localhost' (using password: YES/NO)` | 口令错、账号 host 不对 | `mysql -u x -p` 手工验一次；容器里账号 host 必须含 `%` |
| `reason` = `Connection refused` / `Communications link failure` | JDBC 地址或端口不对 | 宿主机直连查 `3306`；compose 里地址必须是 `mysql:3306` |
| `reason` = `Table 'tb_xxx' doesn't exist` | 建表脚本没跑 | `mysql < db/01-schema.sql` 与 `02-data.sql`；容器首次启动才自动初始化 |
| `build` 不是刚构建的时间 | 部署的是旧 WAR | 覆盖 `webapps/lab7-deploy.war` 后删掉同名解压目录再重启 |
| `BindException: Address already in use` | 同机两个 Tomcat | HTTP 端口与 `Server port`（默认 8005）**都要**错开，关闭端口冲突会让第二个实例整体退出 |
| `configSource=default(H2)` 但本来要连 MySQL | 配置文件没被读到 | 相对路径按进程工作目录解析，改用 `-Dlab.db.config` 绝对路径 |

## 8. 本次部署环境记录

| 项 | 值 |
|---|---|
| 操作系统 | Windows 11 家庭版 |
| JDK | 1.8.0_341 |
| Maven | 3.9.6 |
| Tomcat | 9.0.118（`E:\apache-tomcat-9.0.118`） |
| CATALINA_BASE | `tmp/tomcat-base5`（独立实例，HTTP 8085，SHUTDOWN 8005） |
| MySQL | 8.0.44 便携版，`127.0.0.1:3306`，库 `lab7_equipment` |
| 访问地址 | `http://localhost:8085/lab7-deploy/` |
| 数据库初始化 | `db/01-schema.sql` + `db/02-data.sql` |
