package stepdefinitions;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.junit.Assert;

public class FrameworkSmokeSteps {
    private int result;

    @Given("the framework smoke test is ready")
    public void theFrameworkSmokeTestIsReady() {
        result = 0;
    }

    @When("a basic calculation is performed")
    public void aBasicCalculationIsPerformed() {
        result = 2 + 2;
    }

    @Then("the result should be {int}")
    public void theResultShouldBe(int expected) {
        Assert.assertEquals(expected, result);
    }
}
