# Stage 1: Build the Struts application
FROM maven:3.9.9-eclipse-temurin-8 AS build

WORKDIR /app

COPY . .

RUN mvn -B -DskipTests clean package

# Stage 2: Run the application
FROM tomcat:9.0-jdk8-temurin

# Remove default Tomcat applications
RUN rm -rf /usr/local/tomcat/webapps/*

# Deploy the generated WAR as the ROOT application
COPY --from=build /app/target/*.war \
    /usr/local/tomcat/webapps/ROOT.war

ENV PORT=8080
EXPOSE 8080

# Replace Tomcat's default HTTP connector port with $PORT at startup
CMD ["sh", "-c", "sed -i \"s/Connector port=\\\"8080\\\"/Connector port=\\\"${PORT:-8080}\\\"/\" \"$CATALINA_HOME/conf/server.xml\" && exec catalina.sh run"]
