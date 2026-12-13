FROM eclipse-temurin:26-jre

WORKDIR /app

COPY target/taskflow-*-jar-with-dependencies.jar /app/taskflow.jar

RUN mkdir -p /app/data /app/exports

ENTRYPOINT ["java", "-jar", "/app/taskflow.jar"]