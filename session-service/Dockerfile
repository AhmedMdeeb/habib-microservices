FROM eclipse-temurin:17-jre-alpine
EXPOSE 9093
ARG JAR_FILE=build/libs/*.jar
COPY ${JAR_FILE} session-service.jar
HEALTHCHECK --interval=5s --timeout=3s --retries=30 \
    CMD wget -q --spider http://localhost:9093/actuator/health
ENTRYPOINT ["java","-jar","/session-service.jar"]
