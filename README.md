# 🏛️ LexGuard - Enterprise LegalTech Datalake

<p align="center">
  <img src="https://img.shields.io/badge/Spring_Boot_3.2-6DB33F?style=for-the-badge&logo=spring&logoColor=white" alt="Spring Boot" />
  <img src="https://img.shields.io/badge/Java_21-ED8B00?style=for-the-badge&logo=java&logoColor=white" alt="Java 21" />
  <img src="https://img.shields.io/badge/Auth0-EB5424?style=for-the-badge&logo=auth0&logoColor=white" alt="Auth0" />
  <img src="https://img.shields.io/badge/PostgreSQL-316192?style=for-the-badge&logo=postgresql&logoColor=white" alt="PostgreSQL" />
  <img src="https://img.shields.io/badge/Docker-2496ED?style=for-the-badge&logo=docker&logoColor=white" alt="Docker" />
  <img src="https://img.shields.io/badge/Amazon_S3-569A31?style=for-the-badge&logo=amazon-s3&logoColor=white" alt="AWS S3" />
</p>

O **LexGuard** é uma infraestrutura de backend corporativa (API REST) desenvolvida para o nicho de *LegalTech*. Criada para sustentar a gestão imutável de laudos forenses e contratos confidenciais, a plataforma apresenta capacidades avançadas de versionamento histórico, autorização baseada em atributos (ABAC), e armazenamento de objetos elástico (Cloud Storage).

---

## 🚀 Diferenciais de Arquitetura (Enterprise-Grade)

Este projeto foi forjado utilizando padrões rígidos da indústria, substituindo lógicas monolíticas de permissões e storage por pipelines modulares state-of-the-art:

* **🔐 Segurança Desacoplada (ABAC + OPA):** As regras de permissão (ex: "Um estagiário só pode editar contratos na fase de Rascunho") não estão codificadas em regras `if/else` no Java. Elas rodam de forma transparente em um núcleo **Open Policy Agent (OPA)** usando linguagem `Rego`.
* **☁️ Object Storage Cloud (S3/MinIO):** Mídias confidenciais não pesam as tabelas relacionais. O sistema utiliza nativamente a **AWS SDK v2** para injeção física em Data Lakes S3, gerando assinaturas criptográficas efêmeras (*Presigned URLs*) de 10 minutos para download blindado.
* **🕰️ Time Machine Forense (Hibernate Envers):** Todo documento transacionado sofre _shadow copies_ silenciosas acopladas ao JPA por meio do `RevisionRepository`. A Rota temporal `/auditoria` permite que diretores investiguem os estados periciais passados de uma entidade.
* **🛡️ Identity Provider Oauth2:** Gerenciamento de credenciais 100% blindado e delegado ao ecossistema global do **Auth0** com fluxo rígido de validação `JWT`.
* **📊 Swagger UI Hub:** Especificação viva com painel explorador de rotas REST integradas nativamente na compilação do Spring Boot, facilitando a interação manual de devs com as camadas de restrição.

---

## 🛠️ Stack Tecnológica

* **Core:** Java 21, Spring Boot 3.2.x, Maven
* **Engenharia de Dados:** PostgreSQL 16
* **Arquivos na Nuvem:** MinIO (AWS S3 Emulated Object Store) e SDK AWS Original
* **Identidade & Automação:** Auth0 SSO, OPA (Open Policy Agent)
* **Auditoria de Registro:** Spring Data Envers
* **Testes & Integração:** Testcontainers (Isolamento via contêiner per-run), GitHub Actions CI/CD Pipeline

---

## 💻 Rodando Localmente

A estrutura corporativa depende intensamente da virtualização atrelada.

### 1. Subindo Satélites (Banco, Motor Lógico e Cofres S3)
Na raiz do código-fonte, engatilhe o ecossistema Docker para despertar o banco físico e o cofre de arquivos:
```bash
docker-compose up -d
```

### 2. Levantando o Mainframe
Logo que os terminais paralelos se mostrarem operantes:
```bash
mvn spring-boot:run
```
O framework estabelecerá comunicações com as URIs engatando os validadores automáticos e disponibilizará a API em **`http://localhost:8085`**.

### 3. Painel do Arquiteto (OpenAPI 3 / Swagger)
Ao rodar, visite o lançador de métodos oficial para brincar com os `Endpoints` livremente:
👉 **[http://localhost:8085/swagger-ui/index.html](http://localhost:8085/swagger-ui/index.html)**

---

## 🧪 Testes de Confiabilidade Híbrida
Esqueça simulações fracas. O teste local de integração do LexGuard comanda o motor Docker e ergue containers limpos e isolados do Banco de Dados exclusivamente para atestar resiliência e a prova de autorização OPA via `MockMvc` através da lib **Testcontainers**.

---
> 🏛️ Criado para atuar silencioso nos ecossistemas rigorosos do Direito e Compliance de proteção de dados.
# LexGuard
