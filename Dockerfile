FROM nexus-docker.devops.msccruises.com/msccruises/openjdk:17 AS builder

WORKDIR application
ARG JAR_FILE=target/*.jar
COPY ${JAR_FILE} application.jar

RUN java -Djarmode=layertools -jar application.jar extract

FROM nexus-docker.devops.msccruises.com/msccruises/openjdk:17
WORKDIR application
COPY --from=builder application/dependencies/ ./
RUN true
COPY --from=builder application/spring-boot-loader/ ./
RUN true
COPY --from=builder application/snapshot-dependencies/ ./
RUN true
COPY --from=builder application/application/ ./
RUN true

EXPOSE 8080

ENTRYPOINT ["sh", "-c", "java -Dspring.profiles.active=$SPRING_PROFILES_ACTIVE $JAVA_OPTS org.springframework.boot.loader.launch.JarLauncher $APP_ARGS" ]
