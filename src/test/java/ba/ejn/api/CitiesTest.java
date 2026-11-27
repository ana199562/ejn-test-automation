package ba.ejn.api;

import ba.ejn.base.BaseApiTest;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.containsStringIgnoringCase;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;

class CitiesTest extends BaseApiTest {

    private static final String CITIES = "/Cities";
    private static final int PAGE_SIZE = 50;

    @Test
    void returnsFirstPageWithLinkToNextPage() {
        request()
                .get(CITIES)
                .then()
                .statusCode(200)
                .body("value", hasSize(PAGE_SIZE))
                .body("'@odata.nextLink'", containsString("$skip=" + PAGE_SIZE));
    }

    @Test
    void topLimitsNumberOfResults() {
        request()
                .queryParam("$top", 5)
                .get(CITIES)
                .then()
                .statusCode(200)
                .body("value", hasSize(5));
    }

    @Test
    void selectReturnsOnlyRequestedFields() {
        request()
                .queryParam("$select", "Id,Name")
                .queryParam("$top", 1)
                .get(CITIES)
                .then()
                .statusCode(200)
                .body("value[0].keySet()", containsInAnyOrder("Id", "Name"));
    }

    @Test
    void filterByNameReturnsOnlyMatchingCities() {
        request()
                .queryParam("$filter", "contains(Name,'SARAJEVO')")
                .get(CITIES)
                .then()
                .statusCode(200)
                .body("value", not(empty()))
                .body("value.Name", everyItem(containsStringIgnoringCase("sarajevo")));
    }

    @Test
    void countIsReturnedWhenRequested() {
        request()
                .queryParam("$count", true)
                .queryParam("$top", 0)
                .get(CITIES)
                .then()
                .statusCode(200)
                .body("'@odata.count'", greaterThan(0))
                .body("value", empty());
    }

    @Test
    void responseMatchesSchema() {
        request()
                .queryParam("$top", 10)
                .get(CITIES)
                .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath("schemas/city-list.json"));
    }

    // BUG-03: Mostar is listed under Croatia
    @Test
    @Tag("known-bug")
    void mostarBelongsToBosniaAndHerzegovina() {
        request()
                .queryParam("$filter", "Name eq 'Mostar'")
                .get(CITIES)
                .then()
                .statusCode(200)
                .body("value", not(empty()))
                .body("value.CountryEnglishName", everyItem(equalTo("Bosnia and Herzegovina")));
    }

    // BUG-04: the same city exists more than once, the copies differ only in spaces
    @Test
    @Tag("known-bug")
    void sameCityIsNotListedTwice() {
        request()
                .queryParam("$filter", "toupper(trim(Name)) eq 'ZAGREB' and CountryEnglishName eq 'Croatia'")
                .queryParam("$count", true)
                .get(CITIES)
                .then()
                .statusCode(200)
                .body("'@odata.count'", equalTo(1));
    }

    // BUG-05: city names with leading or trailing spaces
    @Test
    @Tag("known-bug")
    void cityNamesHaveNoLeadingOrTrailingSpaces() {
        request()
                .queryParam("$filter", "startswith(Name,' ') or endswith(Name,' ')")
                .queryParam("$count", true)
                .queryParam("$top", 0)
                .get(CITIES)
                .then()
                .statusCode(200)
                .body("'@odata.count'", equalTo(0));
    }

    // BUG-06: placeholder values like "-" or a single letter saved as a city name
    @Test
    @Tag("known-bug")
    void cityNamesAreNotPlaceholders() {
        request()
                .queryParam("$filter", "length(trim(Name)) lt 2")
                .queryParam("$count", true)
                .queryParam("$top", 0)
                .get(CITIES)
                .then()
                .statusCode(200)
                .body("'@odata.count'", equalTo(0));
    }
}
