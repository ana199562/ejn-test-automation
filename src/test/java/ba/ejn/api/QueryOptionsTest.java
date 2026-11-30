package ba.ejn.api;

import ba.ejn.base.BaseApiTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;

class QueryOptionsTest extends BaseApiTest {

    private static final String CITIES = "/Cities";

    @Test
    void topAtMaximumLimitIsAccepted() {
        request()
                .queryParam("$top", 1000)
                .get(CITIES)
                .then()
                .statusCode(200)
                .body("value", hasSize(50));
    }

    @Test
    void topAboveMaximumLimitReturnsBadRequest() {
        request()
                .queryParam("$top", 1001)
                .get(CITIES)
                .then()
                .statusCode(400)
                .body("error.message", containsString("1000"));
    }

    @Test
    void negativeTopReturnsBadRequest() {
        request()
                .queryParam("$top", -1)
                .get(CITIES)
                .then()
                .statusCode(400)
                .body("error.message", containsString("$top"));
    }

    @Test
    void nonNumericTopReturnsBadRequest() {
        request()
                .queryParam("$top", "abc")
                .get(CITIES)
                .then()
                .statusCode(400)
                .body("error.message", containsString("$top"));
    }

    @Test
    void negativeSkipReturnsBadRequest() {
        request()
                .queryParam("$skip", -5)
                .get(CITIES)
                .then()
                .statusCode(400)
                .body("error.message", containsString("$skip"));
    }

    @Test
    void skipPastLastRecordReturnsEmptyList() {
        request()
                .queryParam("$skip", 100000)
                .get(CITIES)
                .then()
                .statusCode(200)
                .body("value", empty());
    }

    @Test
    void filterOnUnknownFieldReturnsBadRequest() {
        request()
                .queryParam("$filter", "Population gt 1000")
                .get(CITIES)
                .then()
                .statusCode(400)
                .body("error.message", containsString("Population"));
    }

    @Test
    void unknownResourceReturnsNotFound() {
        request()
                .get("/Gradovi")
                .then()
                .statusCode(404);
    }

    // BUG-01: error response contains the full .NET stack trace and internal class names
    @Test
    @Tag("known-bug")
    void errorResponseDoesNotExposeStackTrace() {
        request()
                .queryParam("$filter", "Population gt 1000")
                .get(CITIES)
                .then()
                .statusCode(400)
                .body("error.innererror", nullValue());
    }

    // BUG-07: 404 comes back with an empty body, while 400 returns a JSON error
    @Test
    @Tag("known-bug")
    void notFoundResponseHasJsonErrorBody() {
        request()
                .get("/Gradovi")
                .then()
                .statusCode(404)
                .contentType(ContentType.JSON);
    }
}
