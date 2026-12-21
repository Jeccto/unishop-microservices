FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /src
COPY pom.xml .
COPY src src
RUN mvn -q package

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /src/target/app.jar .
COPY --from=build /src/target/lib lib
USER 1000
CMD ["java", "-cp", "app.jar:lib/*", "App"]
