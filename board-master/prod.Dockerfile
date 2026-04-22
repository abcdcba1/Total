FROM maven:3.9-amazoncorretto-17-debian AS build
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline -B
COPY src /app/src
RUN mvn clean package -DskipTests

# Stage 2: Create the final, lightweight runtime image
FROM amazoncorretto:17-al2023-jdk
RUN yum install -y tar gzip shadow-utils
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-Xms1536m", "-Xmx1536m", "-XX:+UseContainerSupport", "-jar", "app.jar"]