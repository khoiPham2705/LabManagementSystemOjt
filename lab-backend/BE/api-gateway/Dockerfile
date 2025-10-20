# ----------------------------------------------------------------------
# STAGE 1: BUILD STAGE
# ----------------------------------------------------------------------
FROM maven:3.9.5-eclipse-temurin-17 AS build
WORKDIR /app

# Copy files directly from the build context (which is the api-gateway folder)
COPY pom.xml .
COPY src ./src
RUN mvn dependency:go-offline -B
# Build the JAR file.
RUN mvn clean package -DskipTests

# ----------------------------------------------------------------------
# STAGE 2: RUNTIME STAGE
# ----------------------------------------------------------------------
FROM eclipse-temurin:17-jre-alpine
ARG JAR_FILE
WORKDIR /opt/app

# The JAR is now directly in the /app/target folder!
COPY --from=build /app/target/${JAR_FILE} app.jar 

EXPOSE 8762

ENTRYPOINT ["java", "-jar", "app.jar"]