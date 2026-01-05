FROM maven:3.9.5-eclipse-temurin-21 AS build
WORKDIR /app

# Copy parent pom and module pom
COPY pom.xml ./pom.xml
COPY log-collector/pom.xml ./log-collector/pom.xml

# Download dependencies
WORKDIR /app/log-collector
RUN mvn dependency:go-offline -B || true

# Copy source code
COPY log-collector/src ./src

# Build the application
RUN mvn clean package -DskipTests spring-boot:repackage

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Copy the built jar
COPY --from=build /app/log-collector/target/log-collector-1.0.0.jar app.jar

# Expose ports (HTTP API and TCP/UDP listeners)
EXPOSE 9090 5140/tcp 5140/udp

# Health check
HEALTHCHECK --interval=30s --timeout=10s --start-period=40s --retries=3 \
  CMD wget --no-verbose --tries=1 --spider http://localhost:9090/metrics || exit 1

ENTRYPOINT ["java", "-jar", "app.jar"]
