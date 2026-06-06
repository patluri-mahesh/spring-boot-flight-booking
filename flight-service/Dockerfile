FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY target/flight-service-1.0.0.jar app.jar
EXPOSE 8082
ENTRYPOINT ["java", "-Dspring.profiles.active=docker", "-jar", "app.jar"]