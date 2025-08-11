# Multi-stage build
FROM gradle:8-jdk17 AS builder

WORKDIR /app
COPY build.gradle settings.gradle ./
COPY src ./src

# Gradle 빌드 (테스트 제외하여 빌드 시간 단축)
RUN gradle build -x test --no-daemon

# Runtime stage
FROM eclipse-temurin:17-jre-alpine

# curl 설치 (헬스체크용)
RUN apk add --no-cache curl

WORKDIR /app

# 빌드된 JAR 파일 복사
COPY --from=builder /app/build/libs/*.jar app.jar

EXPOSE 8080

# JVM 옵션 최적화
ENTRYPOINT ["java", "-Xmx512m", "-Xms256m", "-jar", "app.jar"]