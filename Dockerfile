# WHAT: Multi-stage Docker build for job-service (Render free tier).
# WHY: Render builds this image from GitHub; stage 1 compiles with Maven,
#      stage 2 runs only the jar on a small JRE, so the final image is lean.
# HOW: Build only common + job-service (-pl ... -am), skip tests in image build
#      (tests run in review/CI), then start jar on Render's $PORT.
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY . .
RUN mvn -q -pl job-service -am package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/job-service/target/*.jar app.jar
# Render injects PORT; application.yml reads ${PORT:8084}.
ENV PORT=8084
EXPOSE 8084
ENTRYPOINT ["sh","-c","java -jar app.jar"]
