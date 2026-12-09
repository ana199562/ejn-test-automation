# Test cases

Scope: public OData API (https://open.ejn.gov.ba) and the public portal (https://next.ejn.gov.ba).
No login or API key is needed. All requests are `GET`.

Type: **P** = positive, **N** = negative, **D** = data quality.
Cases marked with a bug ID fail on purpose and are tagged `known-bug` in the code (see [BUGS.md](BUGS.md)).

## Test scenarios

| ID | Scenario | Area |
|---|---|---|
| TS-01 | City list and pagination | API |
| TS-02 | City filtering and data quality | API |
| TS-03 | Contracting authorities | API |
| TS-04 | Validation of `$top` and `$skip` | API |
| TS-05 | Error handling | API |
| TS-06 | Contracting authorities search | UI |
| TS-07 | Suppliers | API |

---

## TS-01 City list and pagination

| ID | Test case | Steps | Expected result | Type | Automated test |
|---|---|---|---|---|---|
| TC-01 | First page has a link to the next page | `GET /Cities` | 200, 50 records, `@odata.nextLink` contains `$skip=50` | P | `CitiesTest.returnsFirstPageWithLinkToNextPage` |
| TC-02 | `$top` limits the number of results | `GET /Cities?$top=5` | 200, exactly 5 records | P | `CitiesTest.topLimitsNumberOfResults` |
| TC-03 | `$select` returns only requested fields | `GET /Cities?$select=Id,Name&$top=1` | 200, record has only `Id` and `Name` | P | `CitiesTest.selectReturnsOnlyRequestedFields` |
| TC-04 | `$count` returns total number | `GET /Cities?$count=true&$top=0` | 200, `@odata.count` > 0, empty list | P | `CitiesTest.countIsReturnedWhenRequested` |
| TC-05 | Response matches JSON schema | `GET /Cities?$top=10` | 200, body matches `schemas/city-list.json` | P | `CitiesTest.responseMatchesSchema` |

## TS-02 City filtering and data quality

| ID | Test case | Steps | Expected result | Type | Automated test |
|---|---|---|---|---|---|
| TC-06 | Filter by part of the name | `GET /Cities?$filter=contains(Name,'SARAJEVO')` | 200, list not empty, every name contains "sarajevo" | P | `CitiesTest.filterByNameReturnsOnlyMatchingCities` |
| TC-07 | Mostar is in Bosnia and Herzegovina | `GET /Cities?$filter=Name eq 'Mostar'` | Every result has country Bosnia and Herzegovina | D | `CitiesTest.mostarBelongsToBosniaAndHerzegovina` (**BUG-03**) |
| TC-08 | City is not listed twice | `$filter=toupper(trim(Name)) eq 'ZAGREB' and CountryEnglishName eq 'Croatia'&$count=true` | `@odata.count` = 1 | D | `CitiesTest.sameCityIsNotListedTwice` (**BUG-04**) |
| TC-09 | Names have no leading or trailing spaces | `$filter=startswith(Name,' ') or endswith(Name,' ')&$count=true&$top=0` | `@odata.count` = 0 | D | `CitiesTest.cityNamesHaveNoLeadingOrTrailingSpaces` (**BUG-05**) |
| TC-10 | Names are not placeholders | `$filter=length(trim(Name)) lt 2&$count=true&$top=0` | `@odata.count` = 0 | D | `CitiesTest.cityNamesAreNotPlaceholders` (**BUG-06**) |

## TS-03 Contracting authorities

| ID | Test case | Steps | Expected result | Type | Automated test |
|---|---|---|---|---|---|
| TC-11 | Authorities have basic data | `GET /ContractingAuthorities?$top=10` | 200, 10 records, `Id`, `Name`, `TaxNumber` filled | P | `ContractingAuthoritiesTest.returnsAuthoritiesWithBasicData` |
| TC-12 | Tax number (JIB) has 13 digits | `GET /ContractingAuthorities?$top=50` | Every `TaxNumber` matches `\d{13}` | D | `ContractingAuthoritiesTest.taxNumberHasThirteenDigits` |
| TC-13 | Filter by city | `$filter=CityName eq 'CAZIN'` | 200, list not empty, every `CityName` is CAZIN | P | `ContractingAuthoritiesTest.filterByCityReturnsOnlyThatCity` |
| TC-14 | Filter by administrative level | `$filter=AdministrativeUnitType eq 'Canton'` | 200, list not empty, every record is Canton | P | `ContractingAuthoritiesTest.filterByAdministrativeLevelReturnsOnlyThatLevel` |
| TC-15 | Hidden responsible person is not returned | `$filter=IsResponsiblePersonVisible eq false and ResponsiblePersonName ne null&$count=true&$top=0` | `@odata.count` = 0 | D | `ContractingAuthoritiesTest.responsiblePersonIsNotReturnedWhenMarkedAsHidden` (**BUG-02**) |

## TS-04 Validation of `$top` and `$skip`

| ID | Test case | Steps | Expected result | Type | Automated test |
|---|---|---|---|---|---|
| TC-16 | `$top` at the limit is accepted | `GET /Cities?$top=1000` | 200, first page of 50 records | P | `QueryOptionsTest.topAtMaximumLimitIsAccepted` |
| TC-17 | `$top` above the limit | `GET /Cities?$top=1001` | 400, message mentions limit 1000 | N | `QueryOptionsTest.topAboveMaximumLimitReturnsBadRequest` |
| TC-18 | Negative `$top` | `GET /Cities?$top=-1` | 400, message mentions `$top` | N | `QueryOptionsTest.negativeTopReturnsBadRequest` |
| TC-19 | Non-numeric `$top` | `GET /Cities?$top=abc` | 400, message mentions `$top` | N | `QueryOptionsTest.nonNumericTopReturnsBadRequest` |
| TC-20 | Negative `$skip` | `GET /Cities?$skip=-5` | 400, message mentions `$skip` | N | `QueryOptionsTest.negativeSkipReturnsBadRequest` |
| TC-21 | `$skip` past the last record | `GET /Cities?$skip=100000` | 200, empty list | N | `QueryOptionsTest.skipPastLastRecordReturnsEmptyList` |

## TS-05 Error handling

| ID | Test case | Steps | Expected result | Type | Automated test |
|---|---|---|---|---|---|
| TC-22 | Filter on unknown field | `GET /Cities?$filter=Population gt 1000` | 400, message names the field | N | `QueryOptionsTest.filterOnUnknownFieldReturnsBadRequest` |
| TC-23 | Unknown resource | `GET /Gradovi` | 404 | N | `QueryOptionsTest.unknownResourceReturnsNotFound` |
| TC-24 | Error does not expose internals | `GET /Cities?$filter=Population gt 1000` | 400 without `innererror` (no stack trace) | N | `QueryOptionsTest.errorResponseDoesNotExposeStackTrace` (**BUG-01**) |
| TC-25 | 404 has a JSON error body | `GET /Gradovi` | 404, `Content-Type: application/json` | N | `QueryOptionsTest.notFoundResponseHasJsonErrorBody` (**BUG-07**) |

## TS-06 Contracting authorities search (UI)

Page: https://next.ejn.gov.ba/en/contracting-authorities

| ID | Test case | Steps | Expected result | Type | Automated test |
|---|---|---|---|---|---|
| TC-26 | Search from the input field | 1. Open the page<br>2. Type "Sarajevo" in "Search by keywords"<br>3. Press Enter | URL contains the keyword, total > 0, every row contains "SARAJEVO" | P | `ContractingAuthoritiesSearchTest.searchFromInputShowsMatchingResults` |
| TC-27 | Total on the page matches the API | 1. Open the page<br>2. Compare the total under the table with `@odata.count` from `/ContractingAuthorities` | Numbers are equal | P | `ContractingAuthoritiesSearchTest.totalOnPageMatchesApiCount` |
| TC-28 | Search is case insensitive | Search for "škola", then for "ŠKOLA" | Same total | P | `ContractingAuthoritiesSearchTest.searchIsCaseInsensitive` |
| TC-29 | Unknown keyword | Search for "qqqxxzz" | "No Rows To Show" is displayed | N | `ContractingAuthoritiesSearchTest.unknownKeywordShowsNoResultsMessage` |
| TC-30 | Rows per page are limited | Open the page with `rows=5000` in the URL | URL is changed to `rows=100`, 100 rows shown | N | `ContractingAuthoritiesSearchTest.rowsPerPageIsLimitedTo100` |
| TC-31 | Search without diacritics | Search for "škola", then for "skola" | Same total | N | `ContractingAuthoritiesSearchTest.searchWithoutDiacriticsFindsSameResults` (**BUG-08**) |
| TC-32 | Spaces around the keyword | Search for "ŠKOLA", then for " ŠKOLA " | Same total | N | `ContractingAuthoritiesSearchTest.spacesAroundKeywordAreIgnored` (**BUG-09**) |
| TC-33 | Invalid page number | Open the page with `page=-3` in the URL | First page with results is shown | N | `ContractingAuthoritiesSearchTest.invalidPageNumberShowsFirstPage` (**BUG-10**) |

## TS-07 Suppliers

| ID | Test case | Steps | Expected result | Type | Automated test |
|---|---|---|---|---|---|
| TC-34 | Suppliers have basic data | `GET /Suppliers?$top=10` | 200, 10 records, `Id` and `Name` filled | P | `SuppliersTest.returnsSuppliersWithBasicData` |
| TC-35 | Filter by city | `$filter=CityName eq 'BANJA LUKA'` | 200, list not empty, every `CityName` is BANJA LUKA | P | `SuppliersTest.filterByCityReturnsOnlyThatCity` |
| TC-36 | Domestic supplier has a 13 digit tax number | `$filter=IsForeign eq false and length(TaxNumber) ne 13&$count=true&$top=0` | `@odata.count` = 0 | D | `SuppliersTest.domesticSupplierTaxNumberHasThirteenDigits` |
| TC-37 | Foreign supplier is not from BiH | `$filter=IsForeign eq true and CountryEnglishName eq 'Bosnia and Herzegovina'&$count=true&$top=0` | `@odata.count` = 0 | D | `SuppliersTest.foreignSupplierIsNotFromBosniaAndHerzegovina` (**BUG-11**) |
| TC-38 | Hidden responsible person is not returned | `$filter=IsResponsiblePersonVisible eq false and ResponsiblePersonName ne null&$count=true&$top=0` | `@odata.count` = 0 | D | `SuppliersTest.responsiblePersonIsNotReturnedWhenMarkedAsHidden` (**BUG-02**) |
