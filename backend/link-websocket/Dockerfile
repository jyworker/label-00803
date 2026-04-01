# ================================
# Link WebSocket Service
# Supports ARM64 (Apple Silicon) and AMD64
# ================================

# Stage 1: Build
FROM --platform=$BUILDPLATFORM maven:3.9-eclipse-temurin-21 AS builder

WORKDIR /build

# Copy entire backend project
COPY . .

# Build all modules
RUN mvn clean package -DskipTests -B -pl link-websocket -am

# Stage 2: Runtime
FROM eclipse-temurin:21-jre-jammy

LABEL maintainer="Link Team"
LABEL description="Link WebSocket Service"

WORKDIR /app

COPY --from=builder /build/link-websocket/target/*.jar app.jar

ENV JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0 -Djava.security.egd=file:/dev/./urandom"

EXPOSE 8084 9090

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
