// src/test/java/tests/UserTests.java
package tests;

import base.BaseTest;
import io.restassured.module.jsv.JsonSchemaValidator;
import org.junit.jupiter.api.*;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class UserTests extends BaseTest {

    private static String token;
    private static String createdUserId;

    @BeforeAll
    static void auth() {
        token = new UserTests().getAuthToken();
    }

    // ── CREATE ───────────────────────────────────────────
    @Test
    @Order(1)
    @DisplayName("POST /users — deve criar usuário com dados válidos")
    void shouldCreateUser() {
        String body = """
            {
              "name": "QA Test User",
              "email": "qa_test_%d@teste.com".formatted(System.currentTimeMillis()),
              "role": "user"
            }
            """;

        createdUserId = given(spec)
                .header("Authorization", "Bearer " + token)
                .body(body)
            .when()
                .post("/users")
            .then()
                .statusCode(201)
                .body("id",    notNullValue())
                .body("name",  equalTo("QA Test User"))
                .body("role",  equalTo("user"))
                // Validação de contrato JSON Schema
                .body(JsonSchemaValidator.matchesJsonSchemaInClasspath("schemas/user-schema.json"))
                .extract().path("id");
    }

    // ── READ ─────────────────────────────────────────────
    @Test
    @Order(2)
    @DisplayName("GET /users/{id} — deve retornar usuário criado")
    void shouldGetUserById() {
        given(spec)
                .header("Authorization", "Bearer " + token)
            .when()
                .get("/users/" + createdUserId)
            .then()
                .statusCode(200)
                .body("id",   equalTo(createdUserId))
                .body("name", equalTo("QA Test User"))
                .body(JsonSchemaValidator.matchesJsonSchemaInClasspath("schemas/user-schema.json"));
    }

    // ── UPDATE ───────────────────────────────────────────
    @Test
    @Order(3)
    @DisplayName("PUT /users/{id} — deve atualizar nome do usuário")
    void shouldUpdateUser() {
        given(spec)
                .header("Authorization", "Bearer " + token)
                .body("""{ "name": "QA Updated User" }""")
            .when()
                .put("/users/" + createdUserId)
            .then()
                .statusCode(200)
                .body("name", equalTo("QA Updated User"));
    }

    // ── DELETE ───────────────────────────────────────────
    @Test
    @Order(4)
    @DisplayName("DELETE /users/{id} — deve excluir usuário criado")
    void shouldDeleteUser() {
        given(spec)
                .header("Authorization", "Bearer " + token)
            .when()
                .delete("/users/" + createdUserId)
            .then()
                .statusCode(204);

        // Confirmar que foi deletado
        given(spec)
                .header("Authorization", "Bearer " + token)
            .when()
                .get("/users/" + createdUserId)
            .then()
                .statusCode(404);
    }

    // ── NEGATIVOS ────────────────────────────────────────
    @Test
    @DisplayName("GET /users/{id} — deve retornar 401 sem token")
    void shouldReturn401WithoutToken() {
        given(spec)
            .when()
                .get("/users/qualquer-id")
            .then()
                .statusCode(401)
                .body("message", containsString("Unauthorized"));
    }

    @Test
    @DisplayName("POST /users — deve retornar 400 com body inválido")
    void shouldReturn400WithInvalidBody() {
        given(spec)
                .header("Authorization", "Bearer " + token)
                .body("""{ "name": "" }""")
            .when()
                .post("/users")
            .then()
                .statusCode(400)
                .body("errors", hasSize(greaterThan(0)));
    }
}
