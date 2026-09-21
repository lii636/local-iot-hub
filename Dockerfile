# syntax=docker/dockerfile:1

FROM node:22-alpine AS frontend
WORKDIR /build/web

COPY web/package.json web/package-lock.json ./
RUN --mount=type=cache,target=/root/.npm \
    npm ci

COPY web/ ./
RUN npm run build

FROM gradle:8.14-jdk21-alpine AS build
WORKDIR /app

# Cold Maven resolution is silent for minutes; default 512m heap makes it worse.
ENV GRADLE_OPTS="-Dorg.gradle.daemon=false -Dorg.gradle.jvmargs=-Xmx1g -XX:MaxMetaspaceSize=512m"

COPY settings.gradle.kts build.gradle.kts checkstyle.xml ./
COPY src ./src
COPY --from=frontend /build/src/main/resources/static/home ./src/main/resources/static/home

RUN --mount=type=cache,target=/home/gradle/.gradle \
    gradle bootJar -PskipFrontend --no-daemon -x test --console=plain

# ---- Runtime ----
FROM eclipse-temurin:21-jre-alpine AS runtime

RUN apk add --no-cache curl \
    && addgroup -S app \
    && adduser -S app -G app

WORKDIR /app

COPY --from=build /app/build/libs/Smart-Home-Manager-1.0.jar app.jar
RUN mkdir -p /app/logs \
    && chown app:app app.jar /app/logs

USER app

EXPOSE 8080

HEALTHCHECK --interval=30s --timeout=5s --start-period=40s --retries=5 \
    CMD curl -fsS http://localhost:8080/actuator/health | grep -q '"status":"UP"' || exit 1

ENTRYPOINT ["java", "-jar", "app.jar"]
