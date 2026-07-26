# ==================== 后端 Dockerfile ====================
# 阶段1：Maven 构建
FROM maven:3.9-eclipse-temurin-17 AS builder

WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests -q

# 阶段2：运行
FROM eclipse-temurin:17-jre-alpine AS runtime

WORKDIR /app

# 复制 jar
COPY --from=builder /app/target/fgcoffee.jar app.jar

# 创建上传目录
RUN mkdir -p /app/uploads/images

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
