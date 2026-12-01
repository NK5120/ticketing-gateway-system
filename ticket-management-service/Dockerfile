# *************************************************************************************************
# Stage 1: Build common-lib and the target microservice from the root multi-module project
# *************************************************************************************************
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

ARG SERVICE_DIR

# Copy parent pom and all module pom.xml files first for Maven dependency caching
COPY pom.xml .
COPY common-lib/pom.xml ./common-lib/
COPY api-gateway/pom.xml ./api-gateway/
COPY user-authentication-service/pom.xml ./user-authentication-service/
COPY ticket-management-service/pom.xml ./ticket-management-service/
COPY notification-service/pom.xml ./notification-service/

# Download external Maven dependencies (cached unless a pom.xml changes)
RUN mvn dependency:go-offline -pl ${SERVICE_DIR} -am -B

# Copy common-lib and the target microservice source code
COPY common-lib/src ./common-lib/src
COPY ${SERVICE_DIR}/src ./${SERVICE_DIR}/src

# Build common-lib (-am = "also-make") and package only the target service
RUN mvn clean package -pl ${SERVICE_DIR} -am -DskipTests -B

# ********************************************************************************
# ***************** Stage 2: Minimal Java 21 JRE runtime *************************
# ********************************************************************************
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

ARG SERVICE_DIR

RUN addgroup -S spring && adduser -S spring -G spring
USER spring:spring

COPY --from=build /app/${SERVICE_DIR}/target/*.jar app.jar

ENTRYPOINT ["java", "-XX:+UseContainerSupport", "-XX:MaxRAMPercentage=75.0", "-jar", "app.jar"]
