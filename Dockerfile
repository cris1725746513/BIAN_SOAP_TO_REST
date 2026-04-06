# ── Build Stage ──────────────────────────────────────────────────────────────
FROM eclipse-temurin:21-jdk-alpine AS build
WORKDIR /workspace

# Copiar wrappers y descriptor primero (cacheo de capas)
COPY mvnw mvnw.cmd ./
COPY .mvn .mvn
COPY pom.xml ./

# Descargar dependencias sin compilar (capa cacheada)
RUN ./mvnw dependency:go-offline -q

# Copiar fuentes y compilar (sin tests, sin quality checks para la imagen)
COPY src src
RUN ./mvnw package -DskipTests -Dcheckstyle.skip=true -Dspotbugs.skip=true -q

# ── Runtime Stage ─────────────────────────────────────────────────────────────
FROM eclipse-temurin:21-jre-alpine AS runtime
WORKDIR /app

# Crear usuario no-root (seguridad: OWASP A05)
RUN addgroup -S appgroup && adduser -S appuser -G appgroup
USER appuser

# Copiar artefacto desde la etapa de build
COPY --from=build /workspace/target/*.jar app.jar

# Puerto de la aplicación
EXPOSE 8080

# Health check para orquestadores
HEALTHCHECK --interval=30s --timeout=5s --start-period=60s --retries=3 \
    CMD wget -q --spider http://localhost:8080/actuator/health || exit 1

# Se activa el perfil "postgres" cuando se use con docker-compose
ENTRYPOINT ["java", "-jar", "app.jar"]
