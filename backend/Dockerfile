# 使用轻量级 Alpine JRE 运行环境
FROM eclipse-temurin:17-jre-alpine

RUN addgroup -S app && adduser -S app -G app

WORKDIR /app

# 将本地打好的 Jar 包复制进镜像，并预建可写的本地图片回退目录
COPY --chown=app:app target/echogarden-backend-1.0.0.jar app.jar
RUN mkdir -p /app/static/images && chown -R app:app /app

USER app
EXPOSE 8080

# 限制 JVM 内存，优化 2C2G 运行
ENTRYPOINT ["java", "-Xms128m", "-Xmx256m", "-XX:MaxMetaspaceSize=128m", "-XX:+UseG1GC", "-jar", "app.jar"]
