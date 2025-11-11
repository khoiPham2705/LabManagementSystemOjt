FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

ARG JAR_FILE=monitoring-0.0.1-SNAPSHOT.jar
COPY target/${JAR_FILE} app.jar

EXPOSE 8086

ENTRYPOINT ["java", "-jar", "app.jar"]
