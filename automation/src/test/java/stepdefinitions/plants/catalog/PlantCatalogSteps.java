package stepdefinitions.plants.catalog;

import hooks.plants.PlantBrowser;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import pages.plants.catalog.PlantCatalogPage;
import pages.plants.PlantStock;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.junit.Assert.*;
import static stepdefinitions.plants.PlantUiSteps.assertCatalog;
import static stepdefinitions.plants.PlantUiSteps.expectedStock;

public class PlantCatalogSteps {
    private final PlantCatalogPage catalog = new PlantCatalogPage(PlantBrowser.driver());
    private PlantStock stockBeforeClick;

    @Then("page {int} shows {int} plant cards alphabetically from {string} to {string}")
    public void alphabetical(int page, int count, String first, String last) {
        activePage(page);
        List<String> names = catalog.names();
        assertEquals(count, names.size());
        assertEquals(first, names.getFirst());
        assertEquals(last, names.getLast());
        assertEquals(names.stream().sorted().toList(), names);
    }

    @When("the visitor selects catalog page {int}")
    public void selectPage(int page) {
        catalog.selectPage(page);
    }

    @Then("the active catalog page is {int}")
    public void activePage(int page) {
        assertEquals(String.valueOf(page), catalog.currentPage());
    }

    @Then("the catalog shows exactly {string} in order")
    public void names(String expected) {
        assertEquals(List.of(expected.split(", ")), catalog.names());
    }

    @When("the visitor searches for {string}")
    public void search(String term) {
        catalog.search(term);
    }

    @Then("the empty catalog says {string}")
    public void empty(String message) {
        assertEquals(List.of(), catalog.names());
        assertEquals(message, catalog.emptyMessage());
    }

    @When("the visitor filters plants by {string}")
    public void filter(String category) {
        catalog.filterBy(category);
    }

    @Then("only these plant categories are displayed")
    public void categories(DataTable expected) {
        Map<String, Long> actual = catalog.categories().stream()
                .collect(Collectors.groupingBy(category -> category, Collectors.counting()));
        assertEquals(expected.asMap(String.class, Long.class), actual);
    }

    @Then("the catalog excludes {string}")
    public void excluded(String names) {
        assertTrue("Unexpected Outdoor plants", Collections.disjoint(catalog.names(), List.of(names.split(", "))));
    }

    @When("the visitor sorts by price from high to low")
    public void sort() {
        catalog.sortByDescendingPrice();
    }

    @Then("catalog prices descend with two decimals starting with")
    public void prices(DataTable expected) {
        List<String> names = catalog.names();
        List<String> prices = catalog.prices();
        assertTrue("Too few plant cards", names.size() >= expected.height());
        for (int i = 0; i < expected.height(); i++) {
            assertEquals(expected.row(i), List.of(names.get(i), prices.get(i)));
        }
        List<BigDecimal> amounts = prices.stream().map(BigDecimal::new).toList();
        amounts.forEach(price -> assertEquals("Decimal places for " + price, 2, price.scale()));
        assertEquals(amounts.stream().sorted(Comparator.reverseOrder()).toList(), amounts);
    }

    @Then("{string} shows a(n) {word} {string} badge with Buy {word}")
    public void cardStock(String name, String color, String label, String buy) {
        assertEquals(name, expectedStock(color, label, buy), catalog.stock(name));
    }

    @When("the client tries to buy {string} from the catalog")
    public void tryBuy(String name) {
        stockBeforeClick = catalog.stock(name);
        catalog.clickBuy(name);
    }

    @Then("the card should have a red {string} badge and a disabled Buy button that prevents navigation")
    public void disabledBuy(String label) {
        assertEquals("Catalog after clicking Buy",
                List.of(expectedStock("red", label, "disabled"), "/client/plants"),
                List.of(stockBeforeClick, catalog.path()));
        assertCatalog(catalog, "/client/plants");
    }

    @When("the visitor opens the card named {string}")
    public void openCard(String name) {
        catalog.openDetails(name);
    }
}
