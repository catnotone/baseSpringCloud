# 所有业务服务共用的运行镜像
# 构建上下文是某个模块的 target 目录，例如 order-service/target
# 项目用 JDK 17 编译，运行时只需要 JRE 17
FROM eclipse-temurin:17-jre

WORKDIR /app

# 只拷贝 Spring Boot 打好的可执行 jar（不拷 *.jar.original）
COPY *-SNAPSHOT.jar /app/app.jar

ENV TZ=Asia/Shanghai

# JAVA_OPTS 由 Deployment 注入，用来限制堆大小
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/app.jar"]
