package stepdefinitions.plants.stock;

import api.plants.PlantStockFixture;
import hooks.plants.PlantBrowser;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.OutputType;
import pages.plants.catalog.PlantCatalogPage;
import pages.plants.details.PlantDetailsPage;
import pages.plants.PlantPurchasePage;
import pages.plants.PlantStock;

import static org.junit.Assert.assertEquals;
import static stepdefinitions.plants.PlantUiSteps.expectedStock;

public class PlantStockSteps {
    private Scenario scenario;
    private PlantStockFixture plant;
    private PlantCatalogPage catalog;
    private PlantDetailsPage details;
    private PlantPurchasePage purchase;
    private boolean purchased;

    @Before("@225081H and @writes")
    public void recordScenario(Scenario scenario) {
        this.scenario = scenario;
    }

    @Given("a test {string} exists with {int} unit(s)")
    public void createPlant(String name, int quantity) {
        catalog = new PlantCatalogPage(PlantBrowser.driver());
        details = new PlantDetailsPage(PlantBrowser.driver());
        purchase = new PlantPurchasePage(PlantBrowser.driver());
        plant = new PlantStockFixture();
        plant.create(name, quantity);
        scenario.log("Plant " + plant.id() + " (" + plant.name() + "), initial quantity " + quantity);
        assertEquals("Initial admin quantity", quantity, plant.quantity());
    }

    @When("the client searches for the test plant")
    public void findPlant() {
        catalog.search(plant.name());
    }

    @Then("the test card should show a {word} {string} badge with Buy {word}")
    public void checkCard(String color, String label, String buy) {
        PlantStock actual = catalog.stock(plant.name());
        PlantStock expected = expectedStock(color, label, buy);
        if (!expected.buyEnabled() && actual.buyEnabled()) {
            // Preserve the catalog evidence before inspecting the inconsistent checkout page.
            screenshot("Catalog before clicking Buy");
            catalog.clickBuy(plant.name());
            assertEquals(plant.name(), purchase.name());
            scenario.log("Buy page shows " + purchase.outOfStockMessage()
                    + ", Confirm Purchase enabled = " + purchase.canConfirm());
        }
        assertEquals(plant.name(), expected, actual);
    }

    @When("the client opens its details and buys the last unit")
    public void purchaseOne() {
        catalog.openDetails(plant.name());
        assertEquals(plant.name(), details.name());
        assertEquals("/client/plants/" + plant.id(), details.path());
        assertEquals(expectedStock("orange", "Only 1 left", "enabled"), details.stock());
        details.clickBuy();
        assertEquals(plant.name(), purchase.name());
        assertEquals("/client/plants/" + plant.id() + "/buy", purchase.path());
        assertEquals("1", purchase.availableStock());
        purchase.confirm(1);
        purchased = true;
    }

    @Then("My Purchases records {int} unit of the test plant")
    public void receipt(int quantity) {
        assertEquals(Integer.toString(quantity), purchase.purchaseQuantity(plant.id()));
        assertEquals("/client/purchases", purchase.path());
        screenshot("My Purchases");
        purchase.openPurchasedPlant(plant.id());
        assertEquals(plant.name(), details.name());
    }

    @Then("admin stock should be {int} and both details and the refreshed catalog should show the plant as sold out")
    public void checkInventory(int expectedQuantity) {
        int quantity = plant.quantity();
        PlantStock onDetails = details.stock();
        screenshot("Details after purchase");
        details.backToCatalog();
        catalog.awaitResults();
        catalog.search(plant.name());
        catalog.refresh();
        PlantStock onCard = catalog.stock(plant.name());

        // Record all observations even when more than one stock assertion fails.
        PlantStock soldOut = expectedStock("red", "Out of Stock", "disabled");
        Inventory expected = new Inventory(expectedQuantity, soldOut, soldOut);
        Inventory actual = new Inventory(quantity, onDetails, onCard);
        scenario.log("Plant " + plant.id() + " expected " + expected + ", observed " + actual);
        assertEquals("Inventory after buying the last unit", expected, actual);
    }

    private record Inventory(int adminQuantity, PlantStock details, PlantStock catalog) {}

    private void screenshot(String caption) {
        scenario.attach(PlantBrowser.driver().getScreenshotAs(OutputType.BYTES), "image/png", caption);
    }

    @After(value = "@225081H and @writes", order = 100)
    public void cleanUp() {
        // A successful purchase creates a permanent sale. The API forbids deleting that plant.
        if (plant != null && !purchased) plant.removeUnsoldRecords();
    }
}
