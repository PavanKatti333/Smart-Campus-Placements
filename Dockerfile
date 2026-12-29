FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build
COPY pom.xml .
COPY src src
RUN echo '<settings><mirrors><mirror><id>google-central</id><mirrorOf>central</mirrorOf><url>https://maven-central.storage-download.googleapis.com/maven2/</url></mirror></mirrors></settings>' > /tmp/settings.xml && mvn -s /tmp/settings.xml -B -ntp -DskipTests package
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /build/target/placement-0.0.1-SNAPSHOT.jar app.jar
USER 10001
ENTRYPOINT ["java","-Xms48m","-Xmx230m","-Xss512k","-XX:ActiveProcessorCount=2","-XX:+UseSerialGC","-Duser.timezone=Asia/Kolkata","-jar","app.jar"]

