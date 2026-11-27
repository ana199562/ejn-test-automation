package ba.ejn.base;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.BeforeAll;

import static io.restassured.RestAssured.given;

public abstract class BaseApiTest {

    @BeforeAll
    static void setUpApi() {
        RestAssured.baseURI = Config.get("api.baseUrl");
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    protected RequestSpecification request() {
        return given().accept(ContentType.JSON);
    }
}
