# 🔌 API Automation Suite

> Suite completa de testes de API com Postman e Rest-Assured — cobertura CRUD, validação de contrato JSON Schema e pipeline CI/CD com Newman.

![CI](https://github.com/Roseleyne/api-automation-suite/actions/workflows/api-tests.yml/badge.svg)
![Postman](https://img.shields.io/badge/Postman-Collection-FF6C37?logo=postman)
![Java](https://img.shields.io/badge/Java-17-007396?logo=java)
![RestAssured](https://img.shields.io/badge/Rest--Assured-5.x-4CAF50)

---

## 📋 Sobre o Projeto

Suite de automação de testes de API cobrindo validação funcional, de contrato e de segurança em múltiplos endpoints. Combina **Postman** para exploração e **Rest-Assured** para automação programática com Java.

Destaques técnicos:
- Cobertura **CRUD completa** com asserções detalhadas
- **JSON Schema Validation** para testes de contrato
- Execução via **Newman** integrada ao pipeline CI/CD
- **Data-driven testing** com datasets externos
- Relatórios HTML automáticos por execução

---

## 🛠️ Stack

| Camada | Tecnologia |
|---|---|
| API Client (exploração) | Postman + Newman |
| Framework (automação) | Rest-Assured 5.x |
| Linguagem | Java 17 |
| Build Tool | Maven |
| Test Runner | JUnit 5 |
| CI/CD | GitHub Actions |
| Reports | Newman HTML Reporter / Allure |

---

## 🏗️ Arquitetura

```
api-automation-suite/
│
├── postman/
│   ├── collections/
│   │   └── API-Suite.postman_collection.json   # Coleção completa
│   └── environments/
│       ├── dev.postman_environment.json
│       ├── qa.postman_environment.json
│       └── prod.postman_environment.json
│
├── src/
│   └── test/
│       └── java/
│           ├── base/
│           │   └── BaseTest.java               # Configurações base
│           ├── tests/
│           │   ├── AuthTests.java
│           │   ├── UserTests.java
│           │   └── SearchTests.java
│           ├── models/
│           │   └── UserModel.java              # POJOs
│           └── utils/
│               ├── SchemaValidator.java
│               └── TestDataFactory.java
│
├── schemas/                                     # JSON Schemas para contrato
│   ├── user-schema.json
│   └── search-response-schema.json
│
├── .github/
│   └── workflows/
│       └── api-tests.yml
│
├── pom.xml
└── README.md
```

---

## ⚡ Como Rodar

### Pré-requisitos
- Java 17+
- Maven 3.8+
- Node.js 18+ (para Newman)
- Postman (opcional, para exploração)

### Instalação

```bash
git clone https://github.com/Roseleyne/api-automation-suite.git
cd api-automation-suite

# Instalar Newman globalmente
npm install -g newman newman-reporter-htmlextra
```

### Execução — Rest-Assured (Java)

```bash
# Todos os testes
mvn test

# Suite específica
mvn test -Dtest=UserTests

# Com relatório Allure
mvn test allure:report
```

### Execução — Newman (Postman)

```bash
# Rodar coleção no ambiente QA
newman run postman/collections/API-Suite.postman_collection.json \
  -e postman/environments/qa.postman_environment.json \
  --reporters htmlextra \
  --reporter-htmlextra-export reports/report.html
```

---

## 🧩 Exemplos de Código

### Teste CRUD com Rest-Assured
```java
@Test
@DisplayName("POST /users — deve criar usuário com dados válidos")
void shouldCreateUserSuccessfully() {
    UserModel payload = TestDataFactory.newUser();

    given()
        .contentType(ContentType.JSON)
        .body(payload)
    .when()
        .post("/users")
    .then()
        .statusCode(201)
        .body("id", notNullValue())
        .body("email", equalTo(payload.getEmail()))
        .body(matchesJsonSchemaInClasspath("schemas/user-schema.json"));
}
```

### Validação de JSON Schema
```java
@Test
@DisplayName("GET /search — response deve estar em conformidade com contrato")
void shouldMatchSearchContractSchema() {
    given()
        .queryParam("q", "São Paulo")
    .when()
        .get("/search")
    .then()
        .statusCode(200)
        .body(matchesJsonSchemaInClasspath("schemas/search-response-schema.json"));
}
```

---

## 📊 Cobertura

| Endpoint | GET | POST | PUT | DELETE | Schema |
|---|---|---|---|---|---|
| /auth | ✅ | ✅ | — | — | ✅ |
| /users | ✅ | ✅ | ✅ | ✅ | ✅ |
| /search | ✅ | — | — | — | ✅ |
| /bookings | ✅ | ✅ | ✅ | ✅ | ✅ |

---

## 👩‍💻 Autora

**Roseleyne Duarte Silva** — Senior QA Engineer | SDET

- 🌐 [Portfolio](https://roseleyne.github.io/portfolio)
- 💼 [LinkedIn](https://www.linkedin.com/in/roseleyne-duarte-silva/)
- 🐙 [GitHub](https://github.com/Roseleyne)
- 📧 roseleyne.duarte@gmail.com
