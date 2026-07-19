# Build WAR with Maven (Java 8), then run on Tomcat 8.5 — same stack family as OpenClinic GA.
FROM maven:3.9-eclipse-temurin-8 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -q -DskipTests package

FROM tomcat:8.5-jdk8
RUN rm -rf /usr/local/tomcat/webapps/*
COPY --from=build /app/target/patient-crud.war /usr/local/tomcat/webapps/ROOT.war
EXPOSE 8080
CMD ["catalina.sh", "run"]
