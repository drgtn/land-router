FROM gradle:9.3-jdk21-jammy AS build
WORKDIR /app
COPY build.gradle settings.gradle api-spec.yaml ./
RUN gradle dependencies openApiGenerate --no-daemon
COPY src/ src/
RUN gradle build -x test --no-daemon

FROM eclipse-temurin:21-jre-jammy
WORKDIR /app
COPY --from=build /app/build/libs/*.jar app.jar
EXPOSE ${SERVER_PORT:-8080}
ENTRYPOINT ["java", "-jar", "app.jar"]
