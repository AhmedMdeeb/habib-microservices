FROM eclipse-temurin:17-jre-alpine
EXPOSE 8888
ARG JAR_FILE=build/libs/*.jar
COPY ${JAR_FILE} config-server.jar
HEALTHCHECK --interval=5s --timeout=3s --retries=30 \
    CMD wget -q --spider http://localhost:8888/actuator/health
ENTRYPOINT ["java","-jar","/config-server.jar"]
