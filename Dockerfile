# =========================
# Stage 1: Build Spring Boot
# =========================
FROM eclipse-temurin:21-jdk AS build

WORKDIR /app

COPY BE/device_maintenance_backend/device_maintenance_backend/ .

RUN sed -i 's/\r$//' gradlew && chmod +x gradlew

RUN ./gradlew clean bootJar -x test --no-daemon

# =========================
# Stage 2: Run Spring Boot
# =========================
FROM eclipse-temurin:21-jre

WORKDIR /app

COPY --from=build /app/build/libs/app.jar /app/app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
