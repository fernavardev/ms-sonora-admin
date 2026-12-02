# ---- Etapa 1: compilar con Maven Wrapper ----
FROM eclipse-temurin:21-jdk AS build

WORKDIR /app
COPY .mvn .mvn
COPY mvnw pom.xml ./
RUN sed -i 's/\r$//' mvnw && chmod +x mvnw && ./mvnw -q -B dependency:go-offline
COPY src src
RUN ./mvnw -q -B clean package -DskipTests

# ---- Etapa 2: imagen liviana solo con el JRE ----
FROM eclipse-temurin:21-jre

WORKDIR /app
RUN useradd --system --no-create-home appuser

COPY --from=build /app/target/ms-sonora-admin-0.0.1-SNAPSHOT.jar /app/sonora-admin.jar

USER appuser
EXPOSE 8082

ENTRYPOINT ["java", "-jar", "/app/sonora-admin.jar"]
