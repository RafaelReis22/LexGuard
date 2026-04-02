# ==========================================
# Estágio 1: Build (Apenas para compilar)
# ==========================================
FROM maven:3.9.6-eclipse-temurin-21-alpine AS builder

WORKDIR /app

# Copia apenas o pom.xml primeiro para usar o cache seguro das camadas do Docker
COPY pom.xml ./
RUN mvn dependency:go-offline -B

# Copia o código e gera o pacote pulando os testes que exijam bancos ativos (já rodou no CI)
COPY src ./src
RUN mvn clean package -DskipTests

# ==========================================
# Estágio 2: Produção (Lean Image)
# ==========================================
# Usamos apenas a JRE alpina (reduzindo a imagem final drasticamente e tornando mais segura)
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

# Copiamos apenas a imagem compilada do 'builder'
COPY --from=builder /app/target/lexguard-0.0.1-SNAPSHOT.jar app.jar

# Libera a porta
EXPOSE 8080

# Inicializa usando heurísticas favoráveis para Containers
ENTRYPOINT ["java", "-Djava.security.egd=file:/dev/./urandom", "-jar", "app.jar"]
