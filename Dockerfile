FROM eclipse-temurin:24-jdk

# Instalar curl para healthcheck
RUN apt-get update && apt-get install -y curl && rm -rf /var/lib/apt/lists/*

WORKDIR /app
COPY target/spring-boot-http3-jetty-0.0.1-SNAPSHOT.jar app.jar
COPY src/main/resources/keystore.p12 keystore.p12

# Criar estrutura de diretórios para o keystore
RUN mkdir -p src/main/resources
COPY src/main/resources/keystore.p12 src/main/resources/keystore.p12
EXPOSE 8444
ENTRYPOINT ["java", "-jar", "app.jar"]