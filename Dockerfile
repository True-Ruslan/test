FROM openjdk:17-jdk-slim

WORKDIR /app

# Copy Maven wrapper and pom.xml for dependency caching
COPY mvnw.cmd .
COPY .mvn .mvn
COPY pom.xml .

# Download dependencies
RUN ./mvnw.cmd dependency:go-offline -B

# Copy source code
COPY src ./src

# Build the application
RUN ./mvnw.cmd clean package -DskipTests

# Create the final image
FROM openjdk:17-jre-slim

WORKDIR /app

# Copy the built JAR file
COPY --from=0 /app/target/test-0.0.1-SNAPSHOT.jar app.jar

# Expose port
EXPOSE 8080

# Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=5s --retries=3 \
    CMD curl -f http://localhost:8080/actuator/health || exit 1

# Run the application
ENTRYPOINT ["java", "-jar", "app.jar"]