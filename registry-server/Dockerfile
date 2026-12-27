FROM eclipse-temurin:17-jre-alpine
EXPOSE 9090
ARG JAR_FILE=build/libs/*.jar
COPY ${JAR_FILE} registry-server.jar
HEALTHCHECK --interval=5s --timeout=3s --retries=30 \
    CMD wget -q --spider http://localhost:9090/actuator/health
ENTRYPOINT ["java","-jar","/registry-server.jar"]
