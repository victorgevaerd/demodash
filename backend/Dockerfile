# ESTÁGIO 1: Build
FROM azul/zulu-openjdk:21 AS builder
WORKDIR /app
COPY .mvn/ .mvn
COPY mvnw pom.xml .editorconfig ./
RUN ./mvnw dependency:go-offline
COPY src ./src
RUN ./mvnw clean package -DskipTests

# ESTÁGIO 2: Runtime
FROM azul/zulu-openjdk:21-jre
WORKDIR /app
COPY --from=builder /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
