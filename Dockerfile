# ---------- Build stage ----------
FROM eclipse-temurin:21-jdk AS build
WORKDIR /workspace

# Copy Gradle wrapper + build scripts first so dependency downloads are cached
COPY gradlew settings.gradle build.gradle ./
COPY gradle gradle
COPY domain/build.gradle domain/
COPY adapter/build.gradle adapter/
COPY application/build.gradle application/
RUN chmod +x gradlew && (./gradlew --no-daemon dependencies > /dev/null || true)

# Copy sources and build the boot jar (tests run in CI, not here)
COPY . .
RUN chmod +x gradlew \
    && ./gradlew --no-daemon :application:bootJar -x test \
    && cp "$(ls application/build/libs/*.jar | grep -v plain)" /workspace/app.jar

# ---------- Runtime stage ----------
FROM eclipse-temurin:21-jre
WORKDIR /app
RUN groupadd --system spring && useradd --system --gid spring spring
USER spring:spring
COPY --from=build /workspace/app.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "/app/app.jar"]
