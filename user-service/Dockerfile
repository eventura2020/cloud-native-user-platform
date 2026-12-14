FROM eclipse-temurin:21-jre

WORKDIR /app

RUN useradd --system --uid 10001 --no-create-home appuser

COPY target/user-service-0.0.1-SNAPSHOT.jar app.jar

USER 10001

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
