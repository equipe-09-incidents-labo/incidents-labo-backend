# Stage 1: Build the Spring Boot JAR with JDK 25
FROM eclipse-temurin:25-jdk-alpine AS build
WORKDIR /app

# Copy Maven wrapper and pom.xml first so Docker caches dependencies
COPY mvnw .
COPY .mvn .mvn
COPY pom.xml .
RUN chmod +x mvnw && ./mvnw dependency:go-offline -B

# Copy source code and build the JAR (tests run in CI)
COPY src src
RUN ./mvnw clean package -DskipTests -B

# Stage 2: Small runtime image with JRE 25
FROM eclipse-temurin:25-jre-alpine
WORKDIR /app

# Run the app as a non-root user for security
RUN addgroup -S appgroup && adduser -S appuser -G appgroup
COPY --from=build /app/target/*.jar app.jar
RUN chown appuser:appgroup app.jar

USER appuser
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]