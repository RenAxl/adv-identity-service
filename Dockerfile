FROM eclipse-temurin:11-jre-jammy

ENV SPRING_PROFILES_ACTIVE=prod

WORKDIR /app

RUN groupadd --system app && useradd --system --gid app app

COPY --chown=app:app target/*.jar app.jar

USER app

EXPOSE 8151

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
