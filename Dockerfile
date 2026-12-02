# 实验五 部署工件：Dockerfile
# 两个阶段：build 阶段用 Maven 打 WAR，run 阶段用 Tomcat 9 运行。
# 关键约束：基础镜像必须是 tomcat:9.0（Servlet 4.0 / javax.*）。
# 用 tomcat:10 或 tomcat:latest 会变成 jakarta.*，与 JavaEE8 基线不兼容。

# ---------- 阶段一：构建 ----------
FROM maven:3.9.6-eclipse-temurin-8 AS build
WORKDIR /src

# 先只拷 pom，把依赖层单独缓存，改代码时不必重新下载依赖
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

COPY src ./src
RUN mvn -B clean package -DskipTests

# ---------- 阶段二：运行 ----------
FROM tomcat:9.0-jdk8-temurin

# 容器内字符集固定 UTF-8，否则中文设备名会乱码
ENV CATALINA_OPTS="-Dfile.encoding=UTF-8" \
    TZ=Asia/Shanghai

# 去掉官方镜像自带的示例应用
RUN rm -rf /usr/local/tomcat/webapps/*

# 以 ROOT.war 部署，访问路径就是 http://host:8080/
# 若希望保留上下文路径 /lab7-deploy，改成对应的文件名即可
COPY --from=build /src/target/lab7-deploy.war /usr/local/tomcat/webapps/ROOT.war

EXPOSE 8080

# 健康检查打的是应用自己的 /health，它会连带检测数据库
HEALTHCHECK --interval=30s --timeout=5s --start-period=40s --retries=3 \
    CMD curl -fsS http://127.0.0.1:8080/health || exit 1

CMD ["catalina.sh", "run"]
