FROM eclipse-temurin:24.0.2_12-jdk as builder
ARG JAR_FILE=./backend/build/libs/*.jar
COPY ${JAR_FILE} application.jar
ENV JAVA_OPTS=""
RUN java -Djarmode=layertools -jar application.jar extract

FROM eclipse-temurin:24.0.2_12-jdk
EXPOSE 8080

COPY --from=builder dependencies/ ./app
COPY --from=builder snapshot-dependencies/ ./app
COPY --from=builder spring-boot-loader/ ./app
COPY --from=builder application/ ./app

WORKDIR ./app
RUN mkdir logs && chmod 777 logs

ENTRYPOINT ["java", "org.springframework.boot.loader.launch.JarLauncher", "${JAVA_OPTS}"]