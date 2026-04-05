FROM eclipse-temurin:21-jdk-alpine

WORKDIR /app

COPY target/wallet-api-1.0.0.jar app.jar

EXPOSE 8080

ENV JAVA_OPTS="-Xmx512m -Xms256m"

ENTRYPOINT ["java", "-jar", "app.jar"]
