FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY pom.xml .
RUN mvn -q -DskipTests dependency:go-offline
COPY src ./src
RUN mvn -q -DskipTests package
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /workspace/target/puntada-exacta-1.0.0-SNAPSHOT.jar app.jar
RUN mkdir -p /app/storage/boletas
EXPOSE 8080
ENV PDF_STORAGE=/app/storage/boletas
ENTRYPOINT ["java", "-jar", "app.jar"]
