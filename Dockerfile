# ========== Stage 1: Build (Java + Maven + Node + Puppeteer) ==========
FROM node:20-slim AS builder

WORKDIR /build

# Instalar Java, Maven y Chromium
RUN apt-get update && apt-get install -y --no-install-recommends \
    maven \
    chromium \
    fonts-liberation \
    libasound2 \
    libatk-bridge2.0-0 \
    libatk1.0-0 \
    libcups2 \
    libdbus-1-3 \
    libdrm2 \
    libgbm1 \
    libgtk-3-0 \
    libnspr4 \
    libnss3 \
    libx11-xcb1 \
    libxcomposite1 \
    libxdamage1 \
    libxrandr2 \
    xdg-utils \
    && rm -rf /var/lib/apt/lists/*


# ---------- Build backend ----------
COPY pom.xml .
RUN mvn dependency:go-offline -B -q || true

COPY src ./src
RUN mvn package -DskipTests -B -q && cp target/*.jar /build/app.jar

# ---------- Instalar Puppeteer ----------
WORKDIR /puppeteer-env
RUN npm init -y && npm install puppeteer

# ========== Stage 2: Runtime (Solo Java, sin npm) ==========
FROM node:20-slim

ENV APP_HOME=/app
ENV APP_NODE_MODULES=/puppeteer-env/node_modules

WORKDIR $APP_HOME

# Instalar Java y Chromium en runtime
RUN apt-get update && apt-get install -y --no-install-recommends \
    maven \
    openjdk-17-jre-headless \
    chromium \
    fonts-liberation \
    libasound2 \
    libatk-bridge2.0-0 \
    libatk1.0-0 \
    libcups2 \
    libdbus-1-3 \
    libdrm2 \
    libgbm1 \
    libgtk-3-0 \
    libnspr4 \
    libnss3 \
    libx11-xcb1 \
    libxcomposite1 \
    libxdamage1 \
    libxrandr2 \
    xdg-utils \
    && rm -rf /var/lib/apt/lists/*

# JAR de la aplicación compilada
COPY --from=builder /build/app.jar ./app.jar

# Copiar puppeteer (YA INSTALADO)
COPY --from=builder /puppeteer-env /puppeteer-env

# Carpeta de descargas compartida con el bot
RUN mkdir -p /srv/luca_files/cfdi && chmod 1777 /srv/luca_files/cfdi

# Variables Puppeteer
ENV PUPPETEER_SKIP_CHROMIUM_DOWNLOAD=true
ENV PUPPETEER_EXECUTABLE_PATH=/usr/bin/chromium

EXPOSE 8081
# ENTRYPOINT estático (en desarrollo lo sobrescribiremos)
ENTRYPOINT ["java", "-jar", "app.jar"]
