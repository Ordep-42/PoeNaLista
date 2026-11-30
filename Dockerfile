# Estágio 1: build da aplicação com cache de dependências Maven
FROM maven:3.9-eclipse-temurin-17 AS build

WORKDIR /workspace

COPY pom.xml .
RUN mvn -B dependency:go-offline

COPY config config
COPY src src
RUN mvn -B package -DskipTests

# Estágio 2: runtime leve apenas com JRE 17
FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

RUN addgroup -S app && adduser -S app -G app

COPY --from=build /workspace/target/poenalista-*.jar /app/app.jar
RUN chown app:app /app/app.jar

USER app

ENV LANG=C.UTF-8

EXPOSE 8080

ENTRYPOINT ["java", "-Dfile.encoding=UTF-8", "-jar", "/app/app.jar"]
