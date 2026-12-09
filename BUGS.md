# Bugs

Found while testing the public API (https://open.ejn.gov.ba) and the portal (https://next.ejn.gov.ba) on 26.11.2026.
Each bug has a test tagged `known-bug`, run them with `mvn test -Pknown-bugs`.

| ID | Title | Area | Severity |
|---|---|---|---|
| BUG-01 | Error response exposes .NET stack trace | API | High |
| BUG-02 | Hidden responsible person is returned in the API | API | High |
| BUG-03 | Mostar is listed under Croatia | API | Medium |
| BUG-04 | Same city exists more than once | API | Medium |
| BUG-05 | City names with leading or trailing spaces | API | Low |
| BUG-06 | Placeholder values saved as city names | API | Low |
| BUG-07 | 404 response has no body | API | Low |
| BUG-08 | Search does not work without diacritics | UI | High |
| BUG-09 | Spaces around the keyword change search results | UI | Medium |
| BUG-10 | Negative page number shows an empty table | UI | Low |
| BUG-11 | Supplier from BiH is marked as foreign | API | Low |

---

## BUG-01 Error response exposes .NET stack trace

**Steps**
1. `GET https://open.ejn.gov.ba/Cities?$filter=Population gt 1000`

**Expected:** 400 with a short error message.

**Actual:** 400, but the body also has `error.innererror.stacktrace` with the full .NET stack trace and internal type names like `PPA.EPS.OpenData.Facade.Models.City.CityExtendedListDto`. Any invalid query does the same.

**Impact:** internal structure of the system is visible to anyone, which makes it easier to look for weak spots.

Test: TC-24 `QueryOptionsTest.errorResponseDoesNotExposeStackTrace`

## BUG-02 Hidden responsible person is returned in the API

**Steps**
1. `GET https://open.ejn.gov.ba/ContractingAuthorities?$filter=IsResponsiblePersonVisible eq false and ResponsiblePersonName ne null&$count=true&$top=0`

**Expected:** 0, a person marked as hidden should not be in the response.

**Actual:** 2080. `/Suppliers` has the same problem (13169 records).

**Impact:** personal data is published although the system itself says it shouldn't be. The test only reads the count, so no names end up in the logs.

Tests: TC-15 `ContractingAuthoritiesTest.responsiblePersonIsNotReturnedWhenMarkedAsHidden`, TC-38 `SuppliersTest.responsiblePersonIsNotReturnedWhenMarkedAsHidden`

## BUG-03 Mostar is listed under Croatia

`GET https://open.ejn.gov.ba/Cities?$filter=Name eq 'Mostar'` returns one city, Id 1462, with country Croatia.

Bosnian Mostar exists only as "GRAD MOSTAR", so anyone filtering by the plain name gets the wrong country.

Test: TC-07 `CitiesTest.mostarBelongsToBosniaAndHerzegovina`

## BUG-04 Same city exists more than once

**Steps**
1. `GET https://open.ejn.gov.ba/Cities?$filter=toupper(trim(Name)) eq 'ZAGREB' and CountryEnglishName eq 'Croatia'&$count=true`

**Expected:** 1 record.

**Actual:** 3 records: "Zagreb", " Zagreb" and "  Zagreb".

There are 36 duplicated cities in total. Beograd is there both in Latin and Cyrillic, Ljubljana and Karlovac twice each.

Test: TC-08 `CitiesTest.sameCityIsNotListedTwice`

## BUG-05 City names with leading or trailing spaces

127 city names start or end with a space, e.g. " Zagreb", "North Vancouver ", "CHINA ".
Probably the same root cause as BUG-04, input is saved without trimming.

Query: `$filter=startswith(Name,' ') or endswith(Name,' ')&$count=true&$top=0`

Test: TC-09 `CitiesTest.cityNamesHaveNoLeadingOrTrailingSpaces`

## BUG-06 Placeholder values saved as city names

11 cities have a name shorter than 2 characters: "-", "a", "e", "B"...

Query: `$filter=length(trim(Name)) lt 2&$count=true`

Test: TC-10 `CitiesTest.cityNamesAreNotPlaceholders`

## BUG-07 404 response has no body

`GET https://open.ejn.gov.ba/Gradovi` returns 404 with an empty body and no `Content-Type`.
A 400 returns a JSON error, so clients have to handle two different formats.

Test: TC-25 `QueryOptionsTest.notFoundResponseHasJsonErrorBody`

## BUG-08 Search does not work without diacritics

**Steps**
1. Open https://next.ejn.gov.ba/en/contracting-authorities
2. Search for "škola", note the total
3. Search for "skola"

**Expected:** same results.

**Actual:** 559 results for "škola", only 11 for "skola".

**Impact:** most people type without č, ć, š, đ, ž (phones, foreign keyboards), so they miss almost everything.

Test: TC-31 `ContractingAuthoritiesSearchTest.searchWithoutDiacriticsFindsSameResults`

## BUG-09 Spaces around the keyword change search results

**Steps**
1. Open https://next.ejn.gov.ba/en/contracting-authorities
2. Search for "ŠKOLA", note the total
3. Search for " ŠKOLA " (space before and after)

**Expected:** same results.

**Actual:** 559 vs 518. The spaces also stay in the URL.

Test: TC-32 `ContractingAuthoritiesSearchTest.spacesAroundKeywordAreIgnored`

## BUG-10 Negative page number shows an empty table

Opening https://next.ejn.gov.ba/en/contracting-authorities?page=-3&rows=10 shows "No Rows To Show". Same for `page=99999`.

`rows=5000` on the other hand is corrected to `rows=100`, so `page` should be handled the same way and fall back to the first page.

Test: TC-33 `ContractingAuthoritiesSearchTest.invalidPageNumberShowsFirstPage`

## BUG-11 Supplier from BiH is marked as foreign

`GET https://open.ejn.gov.ba/Suppliers?$filter=IsForeign eq true and CountryEnglishName eq 'Bosnia and Herzegovina'` returns one supplier (Id 68387, GRAD MOSTAR) with `IsForeign` = true.

Only one record, but it means the flag is not checked against the country when a supplier is saved.

Test: TC-37 `SuppliersTest.foreignSupplierIsNotFromBosniaAndHerzegovina`

---

## Other observations (not automated)

- The same field has two names: `IsDefenceAndSecurity` in `/Procedures`, `IsDefenseAndSecurity` in `/LotContracts`.
- Typo in a field name: `NoDivisonIntoLotsExplanation` in `/Procedures`.
- 6 contracts in `/LotContracts` have `Value` = 0.
- `https://next.ejn.gov.ba/robots.txt` returns the home page HTML with status 200.
