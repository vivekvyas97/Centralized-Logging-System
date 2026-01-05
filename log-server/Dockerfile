FROM maven:3.9.5-eclipse-temurin-21 AS build
WORKDIR /app

# Copy parent pom and module pom
COPY pom.xml ./pom.xml
COPY log-server/pom.xml ./log-server/pom.xml

# Download dependencies
WORKDIR /app/log-server
RUN mvn dependency:go-offline -B || true

# Copy source code
COPY log-server/src ./src

# Build the application
RUN mvn clean package -DskipTests spring-boot:repackage

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Create data directory for log storage
RUN mkdir -p /app/data

# Copy the built jar
COPY --from=build /app/log-server/target/log-server-1.0.0.jar app.jar

# Expose port
EXPOSE 8080

# Health check
HEALTHCHECK --interval=30s --timeout=10s --start-period=40s --retries=3 \
  CMD wget --no-verbose --tries=1 --spider http://localhost:8080/metrics || exit 1

ENTRYPOINT ["java", "-jar", "app.jar"]
