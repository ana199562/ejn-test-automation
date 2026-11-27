package ba.ejn.api;

import ba.ejn.base.BaseApiTest;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;

class ContractingAuthoritiesTest extends BaseApiTest {

    private static final String AUTHORITIES = "/ContractingAuthorities";

    @Test
    void returnsAuthoritiesWithBasicData() {
        request()
                .queryParam("$top", 10)
                .get(AUTHORITIES)
                .then()
                .statusCode(200)
                .body("value", hasSize(10))
                .body("value.Id", everyItem(notNullValue()))
                .body("value.Name", everyItem(notNullValue()))
                .body("value.TaxNumber", everyItem(notNullValue()));
    }

    @Test
    void taxNumberHasThirteenDigits() {
        request()
                .queryParam("$top", 50)
                .get(AUTHORITIES)
                .then()
                .statusCode(200)
                .body("value.TaxNumber", everyItem(matchesPattern("\\d{13}")));
    }

    @Test
    void filterByCityReturnsOnlyThatCity() {
        request()
                .queryParam("$filter", "CityName eq 'CAZIN'")
                .get(AUTHORITIES)
                .then()
                .statusCode(200)
                .body("value", not(empty()))
                .body("value.CityName", everyItem(equalTo("CAZIN")));
    }

    @Test
    void filterByAdministrativeLevelReturnsOnlyThatLevel() {
        request()
                .queryParam("$filter", "AdministrativeUnitType eq 'Canton'")
                .get(AUTHORITIES)
                .then()
                .statusCode(200)
                .body("value", not(empty()))
                .body("value.AdministrativeUnitType", everyItem(equalTo("Canton")));
    }

    // BUG-02: name of the responsible person is returned even when it is marked as hidden.
    // $top=0 so that no personal data ends up in the test logs.
    @Test
    @Tag("known-bug")
    void responsiblePersonIsNotReturnedWhenMarkedAsHidden() {
        request()
                .queryParam("$filter", "IsResponsiblePersonVisible eq false and ResponsiblePersonName ne null")
                .queryParam("$count", true)
                .queryParam("$top", 0)
                .get(AUTHORITIES)
                .then()
                .statusCode(200)
                .body("'@odata.count'", equalTo(0));
    }
}
