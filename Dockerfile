FROM node:22-alpine AS frontend
WORKDIR /build/web

COPY web/package.json web/package-lock.json ./
RUN --mount=type=cache,target=/root/.npm \
    npm ci

COPY web/ ./
RUN npm run build

FROM gradle:8.14-jdk21-alpine AS backend
WORKDIR /app

COPY settings.gradle.kts build.gradle.kts ./
COPY src ./src
COPY --from=frontend /build/src/main/resources/static/home ./src/main/resources/static/home

RUN --mount=type=cache,target=/home/gradle/.gradle \
    gradle bootJar --no-daemon -x test --console=plain

FROM eclipse-temurin:21-jre-alpine AS runtime

RUN addgroup -S app \
    && adduser -S app -G app

WORKDIR /app

COPY --from=backend /app/build/libs/*.jar app.jar
RUN chown app:app app.jar

USER app

ENTRYPOINT ["java", "-jar", "app.jar"]
