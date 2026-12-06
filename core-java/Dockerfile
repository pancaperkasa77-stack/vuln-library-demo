# syntax=docker/dockerfile:1
FROM maven:3.6.3-jdk-8 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
# Cache ~/.m2 antar build supaya dependency tidak diunduh ulang
RUN --mount=type=cache,target=/root/.m2 \
    mvn -q -B -Dmaven.wagon.http.retryHandler.count=5 -DskipTests package

FROM openjdk:8u212-jdk
WORKDIR /app
COPY --from=build /app/target/core-java-1.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
