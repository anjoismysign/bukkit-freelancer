# Build stage
FROM maven:3.9.6-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY libs ./libs
COPY src ./src
RUN mvn clean package -DskipTests

# Run stage
FROM eclipse-temurin:21-jdk
WORKDIR /app

# Install Maven - This will be the only Maven installation in the run stage
RUN apt-get update && apt-get install -y maven && rm -rf /var/lib/apt/lists/*

COPY --from=build /app/target/bukkit-freelancer-1.0.jar app.jar

# Expose data directory for persistence
VOLUME /app/data

ENTRYPOINT ["java", "-jar", "app.jar"]
