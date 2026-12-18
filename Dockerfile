# syntax=docker/dockerfile:1

# ---- Build ----
# Imagen con Maven 3.9 + Temurin JDK 21 ya instalados: evita depender de que
# mvnw se descargue Maven solo (eso requiere red y falla en entornos restringidos).
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# Copiar solo el pom.xml primero para cachear las dependencias en una capa
# separada del código fuente (cambia poco; el src cambia mucho).
COPY pom.xml .
RUN mvn -B dependency:go-offline

COPY src ./src
RUN mvn -B -DskipTests package

# ---- Runtime ----
# Imagen JRE (no JDK): más chica, no se necesita compilar nada en producción.
FROM eclipse-temurin:21-jre-jammy
WORKDIR /app

COPY --from=build /app/target/PuntoDeVenta-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
