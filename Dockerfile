# ---------- Etapa 1: compilacion ----------
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app

# Primero solo lo necesario para bajar dependencias (se cachea mientras no cambie el pom)
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw -B dependency:go-offline

COPY src/ src/
# Sin tests: el unico test necesita una BD levantada
RUN ./mvnw -B clean package -DskipTests

# ---------- Etapa 2: ejecucion ----------
FROM eclipse-temurin:21-jre
WORKDIR /app

RUN useradd --system --create-home sirio \
    && mkdir -p /app/uploads/photos \
    && chown -R sirio:sirio /app
USER sirio

COPY --from=build --chown=sirio:sirio /app/target/*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
