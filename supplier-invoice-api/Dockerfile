FROM eclipse-temurin:8-jdk-jammy AS builder
WORKDIR /app

COPY gradlew .
COPY gradle ./gradle
RUN chmod +x ./gradlew

ENV GRADLE_OPTS="-Dorg.gradle.daemon=false"

RUN ./gradlew --version

COPY build.gradle settings.gradle ./

RUN ./gradlew dependencies

COPY src src
RUN ./gradlew bootJar

FROM eclipse-temurin:8-jre-alpine AS runner
WORKDIR /app

RUN addgroup -S appgroup && \
  adduser -S appuser -G appgroup

COPY --from=builder /app/build/libs/*SNAPSHOT.jar app.jar

USER appuser
EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
