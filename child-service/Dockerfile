FROM eclipse-temurin:17-jre-alpine
EXPOSE 9092
ARG JAR_FILE=build/libs/*.jar
COPY ${JAR_FILE} child-service.jar
HEALTHCHECK --interval=5s --timeout=3s --retries=30 \
    CMD wget -q --spider http://localhost:9092/actuator/health
ENTRYPOINT ["java","-jar","/child-service.jar"]
