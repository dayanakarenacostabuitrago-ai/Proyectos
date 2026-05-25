# ─────────────────────────────────────────────────────────────
#  BloodBank — Dockerfile multi-stage
#  Etapa 1: compilar con Maven + JDK 21
#  Etapa 2: imagen mínima de ejecución con JRE 21
# ─────────────────────────────────────────────────────────────

# ── Build ────────────────────────────────────────────────────
FROM eclipse-temurin:21-jdk-alpine AS build

WORKDIR /app

COPY mvnw .
COPY .mvn .mvn
COPY pom.xml .

RUN ./mvnw dependency:go-offline -B

COPY src src
RUN ./mvnw package -DskipTests -B

# ── Runtime ──────────────────────────────────────────────────
FROM eclipse-temurin:21-jre-alpine AS runtime

WORKDIR /app

RUN addgroup -S bloodbank && adduser -S bloodbank -G bloodbank
USER bloodbank

COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080

ENV SPRING_DATASOURCE_URL=jdbc:sqlserver://sqlserver:1433;databaseName=BloodBankDb;encrypt=false;trustServerCertificate=true
ENV SPRING_DATASOURCE_USERNAME=sa
ENV SPRING_DATASOURCE_PASSWORD=sena2026

ENTRYPOINT ["java", "-jar", "app.jar"]
