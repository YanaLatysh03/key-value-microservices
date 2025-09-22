# Dockerfile
FROM eclipse-temurin:17-jdk-alpine

COPY build/libs/*.jar app.jar

ENTRYPOINT ["java", "-Dspring.profiles.active=cloud", "-jar", "/app.jar"]

EXPOSE 8085


