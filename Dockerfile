
FROM maven:3.9.9-eclipse-temurin-17 AS build

WORKDIR /app

COPY pom.xml .
COPY src ./src

RUN mvn clean package dependency:copy-dependencies -DoutputDirectory=target/dependency

FROM eclipse-temurin:17-jre

WORKDIR /app

COPY --from=build /app/target/AdmissionInquirySystem.jar target/AdmissionInquirySystem.jar
COPY --from=build /app/target/dependency target/dependency
COPY --from=build /app/src/main/web src/main/web

EXPOSE 10000

CMD ["sh", "-c", "java -cp 'target/AdmissionInquirySystem.jar:target/dependency/*' com.admission.server.AdmissionHttpServer"]
