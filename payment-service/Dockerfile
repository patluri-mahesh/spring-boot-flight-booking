FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY target/payment-service-1.0.0.jar app.jar
EXPOSE 8083
ENTRYPOINT ["java", "-Dspring.profiles.active=docker", "-jar", "app.jar"]