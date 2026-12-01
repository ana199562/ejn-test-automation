package ba.ejn.ui;

import ba.ejn.base.BaseUiTest;
import ba.ejn.base.Config;
import ba.ejn.ui.pages.ContractingAuthoritiesPage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ContractingAuthoritiesSearchTest extends BaseUiTest {

    private ContractingAuthoritiesPage page;

    @BeforeEach
    void setUpPage() {
        page = new ContractingAuthoritiesPage(driver);
    }

    @Test
    void searchFromInputShowsMatchingResults() {
        page.open().searchFor("Sarajevo");

        assertTrue(page.currentUrl().contains("searchByKeywords=Sarajevo"), "URL: " + page.currentUrl());
        assertTrue(page.totalResults() > 0);
        page.rowTexts().forEach(row ->
                assertTrue(row.toUpperCase().contains("SARAJEVO"), "Row does not match the keyword: " + row));
    }

    @Test
    void totalOnPageMatchesApiCount() {
        int apiCount = given()
                .baseUri(Config.get("api.baseUrl"))
                .queryParam("$count", true)
                .queryParam("$top", 0)
                .get("/ContractingAuthorities")
                .then()
                .statusCode(200)
                .extract()
                .path("'@odata.count'");

        assertEquals(apiCount, page.open().totalResults());
    }

    @Test
    void searchIsCaseInsensitive() {
        int lowerCase = page.openWithKeyword("škola").totalResults();
        int upperCase = page.openWithKeyword("ŠKOLA").totalResults();

        assertEquals(upperCase, lowerCase);
    }

    @Test
    void unknownKeywordShowsNoResultsMessage() {
        page.openWithKeyword("qqqxxzz");

        assertTrue(page.isNoResultsMessageShown());
    }

    @Test
    void rowsPerPageIsLimitedTo100() {
        page.openWithParams("page=1&rows=5000");

        assertTrue(page.showsRows(100), "Expected 100 rows, found " + page.visibleRows());
        assertTrue(page.currentUrl().contains("rows=100"));
    }

    // BUG-08: searching without Bosnian letters (č, ć, š, đ, ž) finds only a fraction of the results
    @Test
    @Tag("known-bug")
    void searchWithoutDiacriticsFindsSameResults() {
        int withDiacritics = page.openWithKeyword("škola").totalResults();
        int withoutDiacritics = page.openWithKeyword("skola").totalResults();

        assertEquals(withDiacritics, withoutDiacritics);
    }

    // BUG-09: spaces around the keyword are not trimmed and change the results
    @Test
    @Tag("known-bug")
    void spacesAroundKeywordAreIgnored() {
        int plain = page.openWithKeyword("ŠKOLA").totalResults();
        int withSpaces = page.openWithKeyword(" ŠKOLA ").totalResults();

        assertEquals(plain, withSpaces);
    }

    // BUG-10: a negative page number shows an empty table instead of the first page
    @Test
    @Tag("known-bug")
    void invalidPageNumberShowsFirstPage() {
        page.openWithParams("page=-3&rows=10");

        assertTrue(page.visibleRows() > 0, "Table is empty for page=-3");
    }
}
