# ----------------------------------------------------------------------
# STAGE 1: BUILD STAGE (Builds the application JAR)
# ----------------------------------------------------------------------
# Use a Maven base image to compile the Java application.
FROM maven:3.9.5-eclipse-temurin-17 AS build

# Set the working directory inside the container
WORKDIR /app

# Copy the pom.xml file first to download dependencies (improves caching)
COPY pom.xml .
RUN mvn dependency:go-offline -B
# Copy the source code
COPY src ./src

# Build the JAR file. The '-DskipTests' flag skips running tests.
# The result will be in the 'target/' directory.
RUN mvn clean package -DskipTests

# ----------------------------------------------------------------------
# STAGE 2: RUNTIME STAGE (Creates the final, small runtime image)
# ----------------------------------------------------------------------
# Use a lightweight JRE base image (less than 100MB) for production
# This stage only contains the necessary Java Runtime Environment (JRE)
FROM eclipse-temurin:17-jre-alpine

# Define a build argument for the JAR file name. This value is passed
# from the 'docker-compose.yml' file.
ARG JAR_FILE

# Set the working directory for the application
WORKDIR /opt/app

# Copy the built JAR file from the 'build' stage into the runtime image.
# We are copying the final JAR from the path defined in Stage 1.
COPY --from=build /app/target/${JAR_FILE} app.jar

# Expose the default Spring Boot web port (8083)
EXPOSE 8083

# Define the entry point to run the application
# We use the 'exec' form (as a JSON array) which is the preferred and safest way.
ENTRYPOINT ["java", "-jar", "app.jar"]
