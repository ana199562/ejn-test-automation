package ba.ejn.api;

import ba.ejn.base.BaseApiTest;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;

class SuppliersTest extends BaseApiTest {

    private static final String SUPPLIERS = "/Suppliers";

    @Test
    void returnsSuppliersWithBasicData() {
        request()
                .queryParam("$top", 10)
                .get(SUPPLIERS)
                .then()
                .statusCode(200)
                .body("value", hasSize(10))
                .body("value.Id", everyItem(notNullValue()))
                .body("value.Name", everyItem(notNullValue()));
    }

    @Test
    void filterByCityReturnsOnlyThatCity() {
        request()
                .queryParam("$filter", "CityName eq 'BANJA LUKA'")
                .get(SUPPLIERS)
                .then()
                .statusCode(200)
                .body("value", not(empty()))
                .body("value.CityName", everyItem(equalTo("BANJA LUKA")));
    }

    @Test
    void domesticSupplierTaxNumberHasThirteenDigits() {
        request()
                .queryParam("$filter", "IsForeign eq false and length(TaxNumber) ne 13")
                .queryParam("$count", true)
                .queryParam("$top", 0)
                .get(SUPPLIERS)
                .then()
                .statusCode(200)
                .body("'@odata.count'", equalTo(0));
    }

    // BUG-11: a supplier from BiH is marked as foreign
    @Test
    @Tag("known-bug")
    void foreignSupplierIsNotFromBosniaAndHerzegovina() {
        request()
                .queryParam("$filter", "IsForeign eq true and CountryEnglishName eq 'Bosnia and Herzegovina'")
                .queryParam("$count", true)
                .queryParam("$top", 0)
                .get(SUPPLIERS)
                .then()
                .statusCode(200)
                .body("'@odata.count'", equalTo(0));
    }

    // BUG-02: same as for contracting authorities, $top=0 keeps names out of the logs
    @Test
    @Tag("known-bug")
    void responsiblePersonIsNotReturnedWhenMarkedAsHidden() {
        request()
                .queryParam("$filter", "IsResponsiblePersonVisible eq false and ResponsiblePersonName ne null")
                .queryParam("$count", true)
                .queryParam("$top", 0)
                .get(SUPPLIERS)
                .then()
                .statusCode(200)
                .body("'@odata.count'", equalTo(0));
    }
}
