# Una sola imagen con todo: la web de Angular se compila y queda servida por la API.
# Así hay una sola dirección pública y no hace falta CORS.

# 1. Compilar la web
FROM node:24-alpine AS web
WORKDIR /web
COPY web/package.json web/package-lock.json ./
RUN npm ci
COPY web/ ./
RUN npm run build

# 2. Compilar la API con la web adentro (Spring sirve lo que haya en resources/static)
FROM eclipse-temurin:21-jdk AS api
WORKDIR /api
COPY api/ ./
COPY --from=web /web/dist/web/browser/ src/main/resources/static/
RUN sh mvnw -B -DskipTests package

# 3. Imagen final: solo Java y el jar
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=api /api/target/*.jar app.jar
USER 1000
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=70", "-jar", "app.jar"]
