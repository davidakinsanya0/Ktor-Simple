# Stage 1: Build
FROM gradle:8.3-jdk17 AS build
WORKDIR /app

# Copy project files
COPY build.gradle.kts settings.gradle.kts gradlew ./
COPY gradle ./gradle
COPY src ./src

# Build fat jar
RUN ./gradlew clean build shadowJar

# Stage 2: Runtime
FROM openjdk:17-jdk-slim
WORKDIR /app

COPY .env .env

# Copy fat jar from build stage
COPY --from=build /app/build/libs/ktor-app-all.jar app.jar

# Expose Ktor port
EXPOSE 8080

# Run the Ktor application
ENTRYPOINT ["java", "-jar", "app.jar"]