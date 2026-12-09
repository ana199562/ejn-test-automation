package ba.ejn.ui.pages;

import ba.ejn.base.Config;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;

public class ContractingAuthoritiesPage {

    private static final By SEARCH_INPUT = By.cssSelector("input[placeholder='Search by keywords']");
    private static final By TOTAL_RESULTS = By.cssSelector(".total-pages span:last-child");
    private static final By TABLE_ROWS = By.cssSelector(".ag-center-cols-container .ag-row");
    private static final By NO_RESULTS_MESSAGE = By.cssSelector(".ag-overlay-no-rows-center");

    private final WebDriver driver;
    private final WebDriverWait wait;
    private final String pageUrl;

    public ContractingAuthoritiesPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        this.pageUrl = Config.get("ui.baseUrl") + "/contracting-authorities";
    }

    public ContractingAuthoritiesPage open() {
        driver.get(pageUrl);
        waitForTable();
        return this;
    }

    public ContractingAuthoritiesPage openWithParams(String params) {
        driver.get(pageUrl + "?" + params);
        waitForTable();
        return this;
    }

    public ContractingAuthoritiesPage openWithKeyword(String keyword) {
        return openWithParams("page=1&rows=10&searchByKeywords=" + encode(keyword));
    }

    public ContractingAuthoritiesPage searchFor(String keyword) {
        String totalBefore = currentTotalText();
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(SEARCH_INPUT));
        input.clear();
        input.sendKeys(keyword, Keys.ENTER);
        wait.until(ExpectedConditions.urlContains("searchByKeywords=" + encode(keyword)));
        wait.until(d -> !currentTotalText().equals(totalBefore));
        return this;
    }

    public int totalResults() {
        String total = wait.until(ExpectedConditions.visibilityOfElementLocated(TOTAL_RESULTS)).getText();
        return Integer.parseInt(total.trim());
    }

    public int visibleRows() {
        return driver.findElements(TABLE_ROWS).size();
    }

    // the table can reload after the page fixes the URL, so give it time to show the expected rows
    public boolean showsRows(int expectedCount) {
        try {
            wait.until(d -> d.findElements(TABLE_ROWS).size() == expectedCount);
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    public List<String> rowTexts() {
        try {
            return driver.findElements(TABLE_ROWS).stream()
                    .map(WebElement::getText)
                    .toList();
        } catch (StaleElementReferenceException e) {
            return List.of();
        }
    }

    // rows are redrawn one by one after a search, so give them time to show the new results
    public boolean allRowsContain(String text) {
        try {
            wait.until(d -> {
                List<String> rows = rowTexts();
                return !rows.isEmpty() && rows.stream().allMatch(row -> row.toUpperCase().contains(text.toUpperCase()));
            });
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    public boolean isNoResultsMessageShown() {
        return !driver.findElements(NO_RESULTS_MESSAGE).isEmpty();
    }

    public String currentUrl() {
        return driver.getCurrentUrl();
    }

    // the table is ready when it shows either rows or the "No Rows To Show" message
    private void waitForTable() {
        wait.until(d -> !d.findElements(TABLE_ROWS).isEmpty() || !d.findElements(NO_RESULTS_MESSAGE).isEmpty());
    }

    private String currentTotalText() {
        List<WebElement> total = driver.findElements(TOTAL_RESULTS);
        return total.isEmpty() ? "" : total.get(0).getText();
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8).replace("+", "%20");
    }
}
