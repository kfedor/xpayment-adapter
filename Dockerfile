FROM openjdk:21-jdk-slim
WORKDIR /app
COPY target/xpayment-adapter-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
EXPOSE 8443
EXPOSE 5005
HEALTHCHECK --interval=20s --timeout=5s --start-period=60s --retries=3 \
  CMD curl -f http://localhost:8080/api/v1/status || exit 1
ENTRYPOINT ["java", "-agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=*:5005", "-jar", "app.jar"]
