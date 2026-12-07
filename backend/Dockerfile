# ---- Étape 1 : compilation avec Maven + JDK 21 ----
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# Les dépendances d'abord : cette couche est mise en cache tant que le pom.xml ne change pas
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

COPY src ./src
RUN mvn -B -q package -DskipTests

# ---- Étape 2 : image d'exécution légère (JRE seulement) ----
FROM eclipse-temurin:21-jre
WORKDIR /app

# Utilisateur non-root ; /app/data contiendra la base H2 (à monter dans un volume)
RUN useradd --system --no-create-home creditsim && mkdir -p /app/data && chown creditsim /app/data
USER creditsim

COPY --from=build /app/target/*.jar app.jar

ENV SPRING_DATASOURCE_URL="jdbc:h2:file:/app/data/creditsim_db;AUTO_SERVER=TRUE"
VOLUME /app/data
EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
