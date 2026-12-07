# Imagen para desplegar la API de citas de la clínica Sur Salud en la nube (Render, Railway, etc.)
# Estudiante: Enoth Salcedo Blandon · Docente: Elizabeth Paola Narváez Paz

# Etapa 1: compila y empaqueta el .JAR con Maven (mvn clean package)
FROM maven:3.9-eclipse-temurin-21 AS construccion
WORKDIR /app
COPY pom.xml .
RUN mvn -q dependency:go-offline
COPY src ./src
RUN mvn -q clean package -DskipTests

# Etapa 2: imagen liviana solo con el JRE y el .JAR
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=construccion /app/target/citas-sursalud.jar app.jar
ENV PORT=8080
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
