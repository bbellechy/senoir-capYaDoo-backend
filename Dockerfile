# Step 1: Build stage
FROM maven:3.9.6-eclipse-temurin-21 AS build
WORKDIR /workspace

# copy only pom.xml first (cache dependencies)
COPY pom.xml .

# download dependencies
RUN mvn dependency:go-offline -B

# copy all source code
COPY src ./src

# build project
RUN mvn clean package -DskipTests

# Step 2: Runtime stage
FROM eclipse-temurin:21-jre
WORKDIR /app

# copy jar file from build stage
COPY --from=build /workspace/target/*.jar app.jar

# run application
ENTRYPOINT ["java","-jar","app.jar"]
