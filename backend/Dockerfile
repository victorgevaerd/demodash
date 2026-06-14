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
# Flags dimensionadas para instâncias de 512 MB (ex.: Render free/starter):
# - MaxRAMPercentage=65: heap ~333 MB, deixando margem para metaspace/threads/nativo.
# - MaxMetaspaceSize=128m: evita creep de metaspace empurrando o RSS do container.
# - UseSerialGC: menor footprint nativo/overhead que o G1 em heap pequeno (<512 MB),
#   recomendado para containers minúsculos — libera RSS e CPU (a instância tem 0.1 CPU).
# - ExitOnOutOfMemoryError: em OOM interno, encerra o processo de forma limpa e
#   determinística (reinício rápido) em vez de GC thrashing prolongado.
ENTRYPOINT ["java", \
  "-XX:MaxRAMPercentage=65.0", \
  "-XX:MaxMetaspaceSize=128m", \
  "-XX:+UseSerialGC", \
  "-XX:+ExitOnOutOfMemoryError", \
  "-jar", "/app/app.jar"]
