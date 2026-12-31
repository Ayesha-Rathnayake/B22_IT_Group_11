package stepdefinitions.sales;

import api.sales.SalesApiClient;
import api.sales.SalesFixture;
import hooks.sales.SalesBrowser;
import pages.plants.management.AdminPlantPage;
import pages.sales.AdminSalesPage;
import io.cucumber.java.After;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import org.openqa.selenium.WebElement;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.Assert.*;
import static utils.plants.PlantStoreConfig.CLIENT_USER;

public final class SalesUiSteps {
    private final SalesFixture fixture = new SalesFixture(new SalesApiClient());
    private AdminSalesPage page;
    private AdminPlantPage plantPage;
    private SalesFixture.Plant plant;
    private final List<SalesFixture.Plant> dropdownPlants = new ArrayList<>();
    private List<List<String>> beforeFilter;
    private Integer countBefore;

    @Given("an admin is signed in for sales UI")
    public void login() {
        plantPage = new AdminPlantPage(SalesBrowser.driver());
        plantPage.loginAsAdmin();
        page = new AdminSalesPage(SalesBrowser.driver());
    }

    @Given("a sales UI test plant {string} with stock {int}")
    public void createPlant(String name, int stock) {
        plant = fixture.plant(name, stock);
    }

    @Given("a second sales UI control plant with stock 1")
    public void controlPlant() { fixture.plant("Control plant", 1); }

    @Given("sales UI dropdown fixtures with stocks 10, 0, 4 and 5")
    public void dropdownData() {
        dropdownPlants.add(fixture.plant("Aloe Vera", 10));
        dropdownPlants.add(fixture.plant("Bamboo", 0));
        dropdownPlants.add(fixture.plant("Cactus", 4));
        dropdownPlants.add(fixture.plant("Fern plant", 5));
    }

    @Given("the sales UI test plant has an admin sale of {int} units")
    public void existingAdminSale(int quantity) {
        fixture.adminSale(plant, quantity);
    }

    @Given("the sales UI test plant has a client purchase of {int} units")
    public void existingClientSale(int quantity) {
        fixture.clientSale(plant, quantity);
    }

    @When("the admin opens the Sell Plant page")
    public void openSell() { page.openSell(); }

    @When("the admin selects the sales UI test plant")
    public void choosePlant() { page.choosePlant(plant.id()); }

    @When("the admin leaves the sales plant unselected")
    public void noPlant() {
        countBefore = fixture.allSales(java.util.Map.of()).size();
        page.choosePlant(null);
    }

    @When("the admin enters sales quantity {string}")
    public void quantity(String quantity) { page.quantity(quantity); }

    @When("the admin clicks Sell")
    public void sell() { page.sell(); }

    @When("the admin cancels the sale")
    public void cancel() { page.cancel(); }

    @When("the admin opens the Sales list")
    public void salesList() { page.openList(); }

    @When("the admin searches sales for {string}")
    public void search(String value) { page.search(value); }

    @When("the admin filters sales by customer type {string}")
    public void customer(String value) { page.filterCustomer(value); }

    @When("the admin enters sales dates from {string} to {string}")
    public void dates(String from, String to) {
        beforeFilter = page.rows().stream().map(page::cells).toList();
        page.dates(from, to, from.compareTo(to) <= 0);
    }

    @When("the admin finds and confirms deletion of the sales UI test sale")
    public void delete() {
        page.search(plant.name());
        page.deleteSale(plant.name());
    }

    @Then("the sales UI should return to the Sales list")
    public void onList() {
        page.awaitSalesList();
        assertEquals("/admin/sales", page.path());
    }

    @Then("the sales UI success message should be {string}")
    public void success(String message) {
        assertEquals(message, page.successMessage());
    }

    @Then("the sales UI test sale should show quantity {int} and total {bigdecimal} with customer Admin")
    public void saleRow(int quantity, BigDecimal total) {
        List<String> cells = page.cells(page.rowForPlant(plant.name()));
        assertTrue("Expected at least five sales columns", cells.size() >= 5);
        assertEquals(plant.name(), cells.get(0));
        assertEquals(quantity, Integer.parseInt(cells.get(1).replace(",", "")));
        assertEquals(0, total.compareTo(new BigDecimal(cells.get(2).replace(",", ""))));
        assertFalse("Sold date missing", cells.get(3).isBlank());
        assertEquals("Admin", cells.get(4));
    }

    @Then("the most recent sales UI test sale should be the first row")
    public void firstRow() {
        assertFalse(page.rows().isEmpty());
        assertEquals(plant.name(), page.cells(page.rows().getFirst()).getFirst());
    }

    @Then("the sales dropdown should contain only in-stock plants in alphabetical order")
    public void dropdown() {
        List<String> options = page.plantOptions();
        assertFalse(options.isEmpty());
        Pattern pattern = Pattern.compile("^(.+) \\(Stock: ([\\d,]+)\\)$");
        List<String> names = new ArrayList<>();
        for (String option : options) {
            Matcher matcher = pattern.matcher(option);
            assertTrue("Unexpected dropdown format: " + option, matcher.matches());
            assertTrue("Unexpected zero stock: " + option,
                    Integer.parseInt(matcher.group(2).replace(",", "")) > 0);
            names.add(matcher.group(1));
        }
        List<String> sorted = names.stream().sorted(String.CASE_INSENSITIVE_ORDER).toList();
        assertEquals("Plants should be sorted by name", sorted, names);
        for (SalesFixture.Plant p : dropdownPlants) {
            if (p.stock() == 0) assertFalse("Out-of-stock plant listed", names.contains(p.name()));
            else assertTrue("Fixture option absent: " + p.name(),
                    options.contains(p.name() + " (Stock: " + p.stock() + ")"));
        }
    }

    @Then("the sales UI {string} field should show {string}")
    public void error(String field, String message) {
        assertEquals("/admin/sales/new", page.path());
        assertEquals(message, page.fieldError(field));
    }

    @Then("the sales UI test plant should have stock {int} and no sale")
    public void noSale(int expectedStock) {
        assertEquals(expectedStock, fixture.stock(plant));
        assertTrue("Sale unexpectedly created", fixture.salesFor(plant).isEmpty());
    }

    @Then("no sale should be created by the empty plant form")
    public void emptyPlantForm() {
        assertEquals("/admin/sales/new", page.path());
        assertEquals(countBefore.intValue(), fixture.allSales(java.util.Map.of()).size());
    }

    @Then("the sold-out sales UI test plant should no longer be in the dropdown")
    public void soldOut() {
        page.openSell();
        assertFalse(page.plantOptions().stream().anyMatch(s -> s.startsWith(plant.name() + " (Stock: ")));
        assertEquals(0, fixture.stock(plant));
    }

    @Then("the Plants list should display stock {int} for the sales UI test plant")
    public void plantStock(int stock) {
        plantPage.openPlantsPage();
        plantPage.searchPlant(plant.name());
        assertEquals(stock, plantPage.getPlantQuantity(plant.id()));
        assertEquals(stock, fixture.stock(plant));
    }

    @Then("the sales list should show the required columns and descending sold dates")
    public void columnsAndDates() {
        List<String> headers = page.headers().stream().map(s -> s.toLowerCase(Locale.ROOT)).toList();
        assertEquals(List.of("plant", "quantity", "total price", "sold date", "customer", "actions"), headers);
        DateTimeFormatter format = DateTimeFormatter.ofPattern("d MMM uuuu, HH:mm", Locale.ENGLISH);
        LocalDateTime previous = null;
        for (WebElement row : page.rows()) {
            LocalDateTime date = LocalDateTime.parse(page.cells(row).get(3), format);
            if (previous != null) assertFalse("Sales are not sorted newest first", date.isAfter(previous));
            previous = date;
        }
    }

    @Then("the visible sales should belong only to {string}")
    public void customerOnly(String customer) {
        String expected = customer.equals("Client") ? CLIENT_USER : customer;
        List<WebElement> rows = page.rows();
        assertFalse("Expected non-empty filtered sales results", rows.isEmpty());
        for (WebElement row : rows) {
            String actual = page.cells(row).get(4);
            if (customer.equals("Client")) {
                assertFalse("An Admin sale appears in the Client filter", actual.equals("Admin"));
                assertFalse("Client username missing", actual.isBlank());
            } else assertEquals(expected, actual);
        }
        assertTrue("Expected prepared fixture among the filtered sales",
                rows.stream().anyMatch(row -> page.cells(row).get(0).equals(plant.name())
                        && page.cells(row).get(4).equals(expected)));
    }

    @Then("the Sales list should display the SRS reversed-date validation message and keep its results")
    public void reversedDate() {
        assertEquals("\"Sold to\" must be on or after \"Sold from\"", page.soldToError());
        assertEquals(beforeFilter, page.rows().stream().map(page::cells).toList());
    }

    @Then("the deleted sales UI test sale should be absent")
    public void deleted() {
        assertTrue(fixture.salesFor(plant).isEmpty());
        assertFalse(page.rows().stream().anyMatch(row -> page.cells(row).get(0).equals(plant.name())));
    }

    @Then("the leap day sales list should show No sales found without a server error")
    public void leapDay() {
        assertEquals("No application error should be displayed", "", page.errorMessage());
        assertTrue("Expected No sales found for the leap day", page.emptyResult());
        assertTrue(page.rows().isEmpty());
    }

    @Then("the Admin header should display {string}")
    public void header(String expected) {
        assertEquals(expected, page.adminHeader());
    }

    @After(value = "@225048N and @ui", order = -1)
    public void cleanup() {
        fixture.cleanup();
    }
}
