FROM bellsoft/liberica-openjre-alpine:17

LABEL maintainer="Driving School System"
LABEL description="Driving School Vehicle & Coach Scheduling System"

WORKDIR /app

COPY target/school-scheduling-1.0.0.jar app.jar

ENV TZ=Asia/Shanghai

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
