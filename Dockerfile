# ========== Stage 1: Build JAR ==========
FROM maven:3.9-eclipse-temurin-17 AS builder
WORKDIR /build
COPY pom.xml .
RUN mvn dependency:go-offline -B -q || true
COPY src ./src
RUN mvn package -DskipTests -B -q && cp target/*.jar /build/app.jar

# ========== Stage 2: Runtime (Solo Java) ==========
FROM eclipse-temurin:17-jre

ENV APP_HOME=/app
ENV APP_NODE_MODULES=/app/node_modules
WORKDIR $APP_HOME

# JAR de la aplicación compilada
COPY --from=builder /build/app.jar ./app.jar

# Carpeta de descargas compartida con el bot
RUN mkdir -p /srv/luca_files/cfdi && chmod 1777 /srv/luca_files/cfdi

EXPOSE 8081
# ENTRYPOINT estático (en desarrollo lo sobrescribiremos)
ENTRYPOINT ["java", "-jar", "app.jar"]