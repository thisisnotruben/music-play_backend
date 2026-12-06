FROM maven:3.10.2-eclipse-temurin-25 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src

RUN mvn package

FROM eclipse-temurin:25-jre-alpine
COPY --from=build /app/target/*.jar /opt/app.jar
RUN apk add curl

EXPOSE 8080
ENTRYPOINT java -jar /opt/app.jar