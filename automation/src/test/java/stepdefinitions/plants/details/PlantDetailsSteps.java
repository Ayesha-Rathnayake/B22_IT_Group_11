package stepdefinitions.plants.details;

import hooks.plants.PlantBrowser;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import pages.plants.PlantPurchasePage;
import pages.plants.details.PlantDetailsPage;

import static org.junit.Assert.assertEquals;
import static stepdefinitions.plants.PlantUiSteps.expectedStock;

public class PlantDetailsSteps {
    private final PlantDetailsPage details = new PlantDetailsPage(PlantBrowser.driver());
    private final PlantPurchasePage purchase = new PlantPurchasePage(PlantBrowser.driver());

    @Then("the visitor sees plant {int} named {string} in {string} priced {string}")
    public void plantDetails(int id, String name, String category, String price) {
        assertEquals(name, details.name());
        assertEquals("/client/plants/" + id, details.path());
        assertEquals(category, details.category());
        assertEquals(price, details.price());
    }

    @Then("the details show a {word} {string} badge with Buy {word}")
    public void detailStock(String color, String label, String buy) {
        assertEquals(expectedStock(color, label, buy), details.stock());
    }

    @Then("the details link reads {string}")
    public void backLink(String text) {
        assertEquals(text, details.backLink());
    }

    @When("the visitor goes directly to plant {int}")
    public void directDetails(int id) {
        details.openPlant(id);
    }

    @When("the visitor follows the back link")
    public void back() {
        details.name();
        details.backToCatalog();
    }

    @Given("a guest views details for plant {int} named {string}")
    public void guestDetails(int id, String name) {
        details.openPlant(id);
        assertEquals(name, details.name());
    }

    @When("the visitor clicks Buy on the details page")
    public void buy() {
        details.clickBuy();
    }

    @Then("the visitor reaches the client login page")
    public void loginPage() {
        assertEquals("/client/login", details.path());
    }

    @Then("the purchase page for plant {int} named {string} is displayed")
    public void purchasePage(int id, String name) {
        assertEquals(name, purchase.name());
        assertEquals("/client/plants/" + id + "/buy", purchase.path());
    }

    @Then("the missing plant message is {string}")
    public void missingPlant(String message) {
        assertEquals(message, details.missingMessage());
    }
}
