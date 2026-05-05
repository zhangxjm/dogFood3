# 构建阶段
FROM maven:3.9.6-eclipse-temurin-17 AS builder

WORKDIR /app

COPY pom.xml .
RUN mvn dependency:go-offline

COPY src ./src
RUN mvn clean package -DskipTests

# 运行阶段
FROM bellsoft/liberica-openjre-alpine:17

WORKDIR /app

RUN addgroup -S studyroom 2>/dev/null || true && \
    adduser -S studyroom -G studyroom 2>/dev/null || true

COPY --from=builder /app/target/*.jar app.jar

RUN chown -R studyroom:studyroom /app 2>/dev/null || true

USER studyroom

EXPOSE 8080

ENV JAVA_OPTS="-Xms256m -Xmx512m"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
