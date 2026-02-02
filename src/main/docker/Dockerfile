FROM amazoncorretto:21-alpine

WORKDIR /app

COPY target/event-patterns-template-service.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]

