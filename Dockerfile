# ---- Stage 1: Build the application using the Gradle Wrapper ----
FROM eclipse-temurin:17-jdk-jammy AS builder
WORKDIR /app

COPY . .

RUN chmod +x gradlew && ./gradlew clean bootJar -x test --no-daemon

# ---- Stage 2: Run the JAR ----
FROM eclipse-temurin:17-jre-jammy
WORKDIR /app

COPY --from=builder /app/build/libs/*.jar app.jar

EXPOSE 8060

ENTRYPOINT ["java", "-jar", "app.jar"]
