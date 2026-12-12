# FitTrack API — Backend RESTful (Spring Boot + JWT)

API RESTful desenvolvida em **Java 21** e **Spring Boot 4** para o sistema **FitTrack — Gestão de Academia**, responsável pelo gerenciamento de matrículas de alunos (CRUD completo), validação de dados, autenticação via **JWT (JSON Web Token)**, **logout seguro com revogação ativa (blacklist)** e **exportação protegida de relatórios em CSV**.

* **Repositório Frontend:** [Math3ux/fittrack](https://github.com/Math3ux/fittrack)

---

## Tecnologias Utilizadas

* **Java 21** & **Spring Boot 4.2.0**
* **Spring Web MVC** (Endpoints RESTful)
* **Spring Data JPA** & **Banco H2 em Memória**
* **Spring Validation** (`jakarta.validation` — Bean Validation nos DTOs)
* **Spring Security** & **JJWT (`0.12.6`)** (Autenticação stateless + Blacklist de tokens revogados)
* **JUnit 5** & **MockMvc** (Testes de integração automatizados)
* **Docker** (Multi-stage build com Maven 3.9 e Eclipse Temurin JRE 21 Alpine)

---

## Estrutura do Projeto

```text
fittrack-api/
├── src/
│   ├── main/
│   │   ├── java/com/fittrack/api/
│   │   │   ├── config/          # CORS, Spring Security e carga inicial (DataInitializer)
│   │   │   ├── controller/      # Endpoints REST (AuthController e AlunoController)
│   │   │   ├── dto/             # Records de entrada/saída com anotações @Valid
│   │   │   ├── exception/       # Tratamento global de erros (GlobalExceptionHandler)
│   │   │   ├── model/           # Entidade JPA (Aluno)
│   │   │   ├── repository/      # Interface Spring Data JPA (AlunoRepository)
│   │   │   ├── security/        # Geração/validação JWT, filtro e blacklist de logout
│   │   │   └── service/         # Regras de negócio e exportação CSV sanitizada
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/com/fittrack/api/
│           └── AlunoIntegrationTest.java
├── Dockerfile
├── .dockerignore
└── pom.xml
```

---

## Endpoints da API

| Método | Endpoint | Acesso | Descrição |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/auth/login` | Público | Autentica credenciais e retorna o token `Bearer JWT` |
| `POST` | `/api/auth/logout` | Autenticado | Revoga o token JWT atual na blacklist (Logout Seguro) |
| `GET` | `/api/alunos` | Autenticado | Lista todos os alunos cadastrados |
| `GET` | `/api/alunos/{id}` | Autenticado | Busca um aluno específico pelo ID |
| `POST` | `/api/alunos` | Autenticado | Cadastra um novo aluno (valida nome, e-mail e unicidade) |
| `PUT` | `/api/alunos/{id}` | Autenticado | Atualiza os dados de um aluno existente |
| `DELETE` | `/api/alunos/{id}` | Autenticado | Remove a matrícula de um aluno |
| `GET` | `/api/alunos/export` | Autenticado | Exporta a lista de alunos em formato `text/csv` |

### Credenciais Padrão (Ambiente de Desenvolvimento)
* **Usuário:** `admin`
* **Senha:** `fittrack123`

---

## Como Executar Localmente

### Pré-requisitos
* **Java JDK 21** instalado
* **Maven 3.9+** (ou utilizar o Maven Wrapper `./mvnw` / `mvnw.cmd` incluso no projeto)

### Passo a passo
```bash
# 1. Clone o repositório
git clone https://github.com/Math3ux/fittrack-api.git
cd fittrack-api

# 2. Execute a aplicação
./mvnw spring-boot:run
```

* A API ficará disponível em: `http://localhost:8080`
* **Console H2:** `http://localhost:8080/h2-console`
  * **JDBC URL:** `jdbc:h2:mem:fittrackdb`
  * **User Name:** `sa` *(senha em branco)*

---

## Como Executar com Docker

Na raiz do repositório `fittrack-api`:

```bash
# 1. Construir a imagem Docker
docker build -t fittrack-api .

# 2. Executar o container na porta 8080
docker run -d -p 8080:8080 --name fittrack-api -e APP_CORS_ALLOWED_ORIGINS="http://localhost:5173,http://localhost:3000" fittrack-api
```

Para acompanhar os logs da inicialização:
```bash
docker logs -f fittrack-api
```

---

## Testes Automatizados

A suíte `AlunoIntegrationTest` valida todo o fluxo de segurança e negócio da aplicação:
* Bloqueio de acesso (`401 Unauthorized`) ao CRUD e à exportação CSV sem token JWT.
* Validação de payloads inválidos (`400 Bad Request`).
* Ciclo completo de `POST`, `GET`, `PUT`, `DELETE` e download do CSV (`GET /api/alunos/export`).
* Invalidação real do token após `POST /api/auth/logout`, bloqueando tentativas posteriores de reuso.

Para executar os testes:
```bash
./mvnw test
```