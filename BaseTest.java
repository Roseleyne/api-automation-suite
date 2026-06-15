// src/test/java/base/BaseTest.java
package base;

import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.BeforeAll;

public class BaseTest {

    protected static RequestSpecification spec;

    @BeforeAll
    public static void setup() {
        String baseUrl = System.getProperty("baseUrl",
                         System.getenv().getOrDefault("API_BASE_URL",
                         "https://api-qa.seuapp.com"));

        spec = new RequestSpecBuilder()
                .setBaseUri(baseUrl)
                .setContentType(ContentType.JSON)
                .addFilter(new RequestLoggingFilter())
                .addFilter(new ResponseLoggingFilter())
                .build();

        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    protected String getAuthToken() {
        return given(spec)
                .body("""
                    {
                      "email": "user@teste.com",
                      "password": "User@123"
                    }
                    """)
                .post("/auth/login")
                .then()
                .statusCode(200)
                .extract()
                .path("token");
    }
}
