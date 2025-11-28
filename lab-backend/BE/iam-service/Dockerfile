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

# Extract JAR layers for better caching
RUN java -Djarmode=layertools -jar target/*.jar extract

# ----------------------------------------------------------------------
# STAGE 2: RUNTIME STAGE (Creates the final, small runtime image)
# ----------------------------------------------------------------------
# Use a lightweight JRE base image (less than 100MB) for production
# This stage only contains the necessary Java Runtime Environment (JRE)
FROM eclipse-temurin:17-jre-alpine

# Set the working directory for the application
WORKDIR /opt/app

# Copy extracted layers in order of least to most frequently changing
# This optimizes Docker layer caching
COPY --from=build /app/dependencies/ ./
COPY --from=build /app/spring-boot-loader/ ./
COPY --from=build /app/snapshot-dependencies/ ./
COPY --from=build /app/application/ ./

# Expose the default Spring Boot web port (5000)
EXPOSE 5000

# Define the entry point to run the application using layered approach
ENTRYPOINT ["java", "org.springframework.boot.loader.launch.JarLauncher"]
