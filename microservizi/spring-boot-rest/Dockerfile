# Multi-stage build del backend Spring Boot.
# STAGE 1 ("build"): Maven+JDK 21 compila il progetto e produce il fat JAR.
# STAGE 2 ("runtime"): solo JRE 21 esegue il JAR -> immagine finale leggera,
# senza Maven né sorgenti a bordo.

# ---------- STAGE 1: build ----------
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# Copio prima il solo pom.xml e scarico le dipendenze: finché il pom non
# cambia, Docker riusa questo layer dalla cache (build molto più veloci).
COPY pom.xml .
RUN mvn -B dependency:go-offline

# Ora il codice sorgente e la build vera e propria (salto i test in immagine).
COPY src ./src
RUN mvn -B clean package -DskipTests

# ---------- STAGE 2: runtime ----------
FROM eclipse-temurin:21-jre AS runtime
WORKDIR /app

# Prendo il JAR prodotto dallo stage "build". Il glob evita di dover scrivere
# a mano nome+versione (spring-boot-rest-0.0.1-SNAPSHOT.jar).
COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
