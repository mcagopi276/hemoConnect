# Multi-stage production Dockerfile for HemoConnect Backend (Java 25 + Spring Boot 3)
FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /app

# Cache Maven dependencies before copying application sources
COPY pom.xml .
RUN mvn -B dependency:go-offline

COPY src ./src
RUN mvn -B -DskipTests clean package

FROM eclipse-temurin:25-jre
WORKDIR /app

# Run as non-root user inside the container
RUN addgroup --system appgroup && adduser --system --ingroup appgroup appuser
COPY --from=build /app/target/hemoconnect-backend-1.0.0.jar app.jar
RUN chown appuser:appgroup app.jar
USER appuser

ENV PORT=8080
EXPOSE 8080

# Constrain JVM heap & metaspace for Render Free (512 MB RAM container)
ENTRYPOINT ["sh", "-c", "java -XX:+UseContainerSupport -XX:MaxRAMPercentage=65.0 -XX:InitialRAMPercentage=30.0 -Djava.security.egd=file:/dev/./urandom -Dserver.port=${PORT:-8080} -jar app.jar"]
