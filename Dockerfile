FROM maven:latest AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn install -DskipTests

FROM openjdk:23
WORKDIR /app
COPY --from=build /app/target/bankcards-0.0.1-SNAPSHOT.jar .
EXPOSE 8080
CMD ["java", "-jar", "bankcards-0.0.1-SNAPSHOT.jar"]