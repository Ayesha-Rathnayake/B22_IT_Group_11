package stepdefinitions.plants;

import hooks.plants.PlantBrowser;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import pages.plants.catalog.PlantCatalogPage;
import pages.plants.PlantStock;

import static org.junit.Assert.*;
import static utils.plants.PlantStoreConfig.CLIENT_USER;

public class PlantUiSteps {
    private final PlantCatalogPage catalog = new PlantCatalogPage(PlantBrowser.driver());

    @When("a guest opens the client home")
    public void openHome() {
        catalog.open("/client");
    }

    @Then("the plant catalog is displayed at {string}")
    public void catalogDisplayed(String path) {
        assertCatalog(catalog, path);
    }

    public static void assertCatalog(PlantCatalogPage catalog, String path) {
        assertEquals("Plant Catalog", catalog.title());
        assertEquals(path, catalog.path());
        catalog.awaitResults();
    }

    @Given("a guest views the plant catalog")
    public void guestCatalog() {
        catalog.open("/client/plants");
        catalogDisplayed("/client/plants");
    }

    @Given("a signed-in client views the plant catalog")
    public void clientCatalog() {
        catalog.open("/client/login");
        login();
        catalogDisplayed("/client/plants");
    }

    @When("the visitor signs in as a client")
    public void login() {
        catalog.signIn();
        assertEquals(CLIENT_USER, catalog.signedInUser());
    }

    public static PlantStock expectedStock(String color, String label, String buy) {
        String hex = switch (color) {
            case "green" -> "#198754";
            case "orange" -> "#fd7e14";
            case "red" -> "#dc3545";
            default -> throw new IllegalArgumentException("Unknown badge color " + color);
        };
        boolean enabled = switch (buy) {
            case "enabled" -> true;
            case "disabled" -> false;
            default -> throw new IllegalArgumentException("Unknown Buy state " + buy);
        };
        return new PlantStock(label, hex, enabled);
    }
}
