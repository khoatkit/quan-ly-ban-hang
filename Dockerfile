# Stage 1: Build ứng dụng với Maven và JDK 21 (Spring Boot 4.2.0)
FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline -B
COPY src ./src
RUN mvn clean package -DskipTests

# Stage 2: Chạy ứng dụng với JRE 21 gọn nhẹ (tối ưu RAM cho Render Free Tier)
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app/target/sales-0.0.1-SNAPSHOT.jar app.jar
RUN mkdir -p /app/uploads/products
EXPOSE 8080
ENTRYPOINT ["sh", "-c", "java -Xmx384m -Dserver.port=${PORT:-8080} -jar app.jar"]
