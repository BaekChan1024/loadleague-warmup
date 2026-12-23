FROM eclipse-temurin:21-jdk-alpine AS build
WORKDIR /src
COPY Main.java .
RUN javac -d /out Main.java

FROM eclipse-temurin:21-jre-alpine
COPY --from=build /out /app
EXPOSE 8080
ENTRYPOINT ["java", "-cp", "/app", "Main"]
