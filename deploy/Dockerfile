# Imagen para Elastic Beanstalk: usa el jar ya compilado (sin Maven en AWS)
FROM eclipse-temurin:21-jre
WORKDIR /app

# Usuario sin privilegios
RUN groupadd --system spring && useradd --system --gid spring spring
USER spring:spring

COPY app.jar app.jar

EXPOSE 8081

# Limita el heap al 75% de la memoria disponible (seguro en t3.micro)
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "/app/app.jar"]
