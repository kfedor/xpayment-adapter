# OpenJDK 21
FROM eclipse-temurin:21-jdk-jammy

# Workdir
WORKDIR /app

# copy JARs
COPY target/*.jar app.jar

# Open ports
EXPOSE 8080 8443 5005

# Params:
# - debug mode ON (5005)
# - TLS-sertificates (if any)
ENV JAVA_OPTS="-agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=*:5005 -Dserver.port=8080 -Dserver.ssl.port=8443"

# Launching an application with support HTTP/HTTPS
ENTRYPOINT ["sh", "-c", "java ${JAVA_OPTS} -jar app.jar"]