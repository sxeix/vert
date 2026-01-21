FROM openjdk:17
WORKDIR /app
COPY target/vert-1.0.0-SNAPSHOT-fat.jar app.jar
EXPOSE 8888
CMD ["java", "-jar", "app.jar"]
