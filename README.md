# T1-Colaboradores

API REST em Java para o gerenciamento de colaboradores em aplicações empresariais. Fornece operações completas de CRUD, validações de regras de negócio, persistência de dados e integração com folhas de pagamento em uma arquitetura em camadas.

## Tecnologias e Pré-requisitos

**Stack Principal:**
- **Java 21** & **Gradle** (Wrapper incluso)
- **Spring Boot** & **Spring Data JPA / Hibernate**
- **PostgreSQL 17** (Desenvolvimento) & **H2** (Testes)
- **SpringDoc OpenAPI** (Swagger UI)
- **JUnit 5**, **Mockito** & **AssertJ**
- **Docker**, **Docker Compose** & **pgAdmin 4**

**Pré-requisitos para execução:**
- JDK 21
- Docker e Docker Compose

## Como Executar

1. **Inicie o banco de dados e o pgAdmin:**
   ```bash
   docker compose up -d
   ```

2. **Inicie a aplicação:**
   ```bash
   ./gradlew bootRun      # Linux / macOS
   gradlew.bat bootRun    # Windows
   ```

3. **Execute os testes automatizados:**
   ```bash
   ./gradlew test
   ```

## Acessos Locais

- **Documentação interativa (Swagger UI):** `http://localhost:8081/swagger-ui/index.html`
- **Gerenciador do Banco (pgAdmin 4):** `http://localhost:8080`
  - **Login:** `admin@admin.com` | **Senha:** `123456`

## Configuração Padrão

**Aplicação (`src/main/resources/application.properties`):**
```properties
server.port=8081
spring.datasource.url=jdbc:postgresql://localhost:5432/postgres
spring.datasource.username=postgres
spring.datasource.password=123456
```

**Containers (`docker-compose.yaml`):**
```yaml
services:
  postgres:
    image: postgres:17
    container_name: postgres
    environment:
      POSTGRES_USER: postgres
      POSTGRES_PASSWORD: 123456
      POSTGRES_DB: postgres
    ports:
      - "5432:5432"

  pgadmin:
    image: dpage/pgadmin4:latest
    container_name: pgadmin4
    environment:
      PGADMIN_DEFAULT_EMAIL: admin@admin.com
      PGADMIN_DEFAULT_PASSWORD: 123456
    ports:
      - "8080:80"
    depends_on:
      - postgres
```

## Aviso de Segurança (Ambiente de Produção)

> [!WARNING]
> **Credenciais exclusivas para laboratório e desenvolvimento local.**
> Todos os usuários, senhas e portas presentes neste projeto têm caráter estritamente didático.

Para implantar esta aplicação em **produção**, realize obrigatoriamente os seguintes ajustes:
1. **Altere todas as credenciais padrão** por senhas fortes e usuários com privilégios restritos.
2. **Oculte variáveis sensíveis:** remova credenciais fixas dos arquivos de configuração e injete-as via variáveis de ambiente (`${DB_USER}`, `${DB_PASSWORD}`), arquivos `.env` ignorados no `.gitignore` ou gerenciadores de segredos.
3. **Restrinja a exposição de portas:** não exponha a porta `5432` do PostgreSQL nem o container do pgAdmin diretamente para a rede pública.
