FROM maven:3.9.5-eclipse-temurin-21 AS build
WORKDIR /app

# Copy parent pom and module pom
COPY pom.xml ./pom.xml
COPY client-service/pom.xml ./client-service/pom.xml

# Download dependencies
WORKDIR /app/client-service
RUN mvn dependency:go-offline -B || true

# Copy source code
COPY client-service/src ./src

# Build the application
RUN mvn clean package -DskipTests spring-boot:repackage

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Copy the built jar
COPY --from=build /app/client-service/target/client-service-1.0.0.jar app.jar

# Expose port for metrics
EXPOSE 8081

# Health check
HEALTHCHECK --interval=30s --timeout=10s --start-period=40s --retries=3 \
  CMD wget --no-verbose --tries=1 --spider http://localhost:8081/metrics || exit 1

ENTRYPOINT ["java", "-jar", "app.jar"]
