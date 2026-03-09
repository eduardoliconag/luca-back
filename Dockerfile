# ========== Stage 1: Build JAR ==========
FROM maven:3.9-eclipse-temurin-17 AS builder
WORKDIR /build

COPY pom.xml .
# Solo descarga dependencias (cache en capa)
RUN mvn dependency:go-offline -B -q || true

COPY src ./src
RUN mvn package -DskipTests -B -q && cp target/*.jar /build/app.jar

# ========== Stage 2: Runtime (Java + Node + Puppeteer) ==========
# Debian Bookworm: Chromium viene como .deb (en Ubuntu es snap y falla en Docker).
# Eclipse Temurin no publica tag "bookworm", por eso usamos Debian + OpenJDK 17.
FROM debian:bookworm-slim

# Java 17 (OpenJDK) + Node 20 + Chromium y dependencias para Puppeteer
RUN apt-get update && apt-get install -y --no-install-recommends \
    ca-certificates curl gnupg \
    openjdk-17-jre-headless \
    chromium \
    fonts-liberation libasound2 libatk-bridge2.0-0 libatk1.0-0 libatspi2.0-0 \
    libcups2 libdbus-1-3 libdrm2 libgbm1 libgtk-3-0 libnspr4 libnss3 \
    libxcomposite1 libxdamage1 libxfixes3 libxkbcommon0 libxrandr2 xdg-utils \
    && curl -fsSL https://deb.nodesource.com/setup_20.x | bash - \
    && apt-get install -y nodejs \
    && rm -rf /var/lib/apt/lists/*

ENV APP_HOME=/app
WORKDIR $APP_HOME

# JAR de la aplicación
COPY --from=builder /build/app.jar ./app.jar

# Script del bot (desde resources; el JAR también lo incluye, pero Node necesita rutas en disco)
COPY --from=builder /build/src/main/resources/jsBot ./jsBot

# Puppeteer usa Chromium del sistema (en Debian el binario es /usr/bin/chromium)
ENV PUPPETEER_SKIP_CHROMIUM_DOWNLOAD=true
ENV PUPPETEER_EXECUTABLE_PATH=/usr/bin/chromium
RUN npm init -y && npm install puppeteer --save

# Carpeta de descargas del bot (ABSOLUTE_PATH = /srv/luca_files)
RUN mkdir -p /srv/luca_files && chmod 1777 /srv/luca_files

# Rutas para el backend (ConexionSATImpl)
ENV APP_NODE_MODULES=$APP_HOME/node_modules
ENV PUPPETEER_HEADLESS=true

EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]
