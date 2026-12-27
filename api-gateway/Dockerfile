FROM eclipse-temurin:17-jre-alpine
EXPOSE 9091
ARG JAR_FILE=build/libs/*.jar
COPY ${JAR_FILE} api-gateway.jar
HEALTHCHECK --interval=5s --timeout=3s --retries=30 \
    CMD wget -q --spider http://localhost:9091/actuator/health
ENTRYPOINT ["java","-jar","/api-gateway.jar"]
