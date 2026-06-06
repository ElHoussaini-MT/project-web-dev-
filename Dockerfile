# ═══ Build Stage ═══
FROM maven:3.9-eclipse-temurin-11 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline -B
COPY src ./src
RUN mvn clean package -DskipTests -q

# ═══ Runtime Stage ═══
FROM tomcat:10.1-jdk11-temurin
RUN rm -rf /usr/local/tomcat/webapps/*
COPY --from=build /app/target/stadiumeats.war /usr/local/tomcat/webapps/stadiumeats.war
EXPOSE 8080
CMD ["catalina.sh", "run"]
