FROM eclipse-temurin:8-jdk-jammy AS builder
WORKDIR /app

COPY gradlew .

COPY --chown=+x gradle ./gradle
RUN ./gradlew --version --no-daemon

COPY build.gradle settings.gradle ./

RUN ./gradlew dependencies --no-daemon

COPY src src

RUN ./gradlew bootJar --no-daemon

FROM eclipse-temurin:8-jre-alpine AS runner
WORKDIR /app

RUN addgroup -S appgroup && \
  adduser -S appuser -G appgroup

COPY --from=builder /app/build/libs/*SNAPSHOT.jar app.jar

USER appuser
EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
