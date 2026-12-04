# Imagen para desplegar en Railway (build multi-etapa con Maven)
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -q -DskipTests package

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
# Memoria limitada para ahorrar credito en la nube
ENV JAVA_TOOL_OPTIONS="-Xmx300m -XX:+UseSerialGC"
ENTRYPOINT ["java","-jar","app.jar"]
