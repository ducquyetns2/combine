FROM eclipse-temurin:21.0.1_12-jdk-jammy
WORKDIR /app
COPY .mvn .mvn
COPY mvwn pom.xml ./
RUN ./mvwn dependency:go-offline
COPY src ./src
CMD ["./mvwn","springboot:run"]
