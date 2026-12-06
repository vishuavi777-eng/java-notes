FROM maven:3.9.11-eclipse-temurin-17 AS build
WORKDIR /src
COPY pom.xml .
RUN mvn -B dependency:go-offline
COPY src/ ./src/
RUN mvn -B verify

FROM eclipse-temurin:17-jre-jammy AS runtime-base
WORKDIR /app
EXPOSE 8080
USER 10001:10001
ENTRYPOINT ["java", "-jar", "/app/app.jar"]

FROM runtime-base AS from-source
COPY --from=build /src/target/employee-delivery-lab.jar /app/app.jar

FROM runtime-base AS runtime
COPY target/employee-delivery-lab.jar /app/app.jar
