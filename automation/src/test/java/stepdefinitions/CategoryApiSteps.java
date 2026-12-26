package stepdefinitions;

import api.CategoryApiClient;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;
import org.junit.Assert;

import java.util.List;

public class CategoryApiSteps {
    private CategoryApiClient apiClient;
    private Response response;

    @Given("the Category Management API is available")
    public void theCategoryManagementApiIsAvailable() {
        apiClient = new CategoryApiClient();
    }

    @When("the admin requests the category list")
    public void theAdminRequestsTheCategoryList() {
        response = apiClient.getCategoryList();
    }

    @Then("the response status code should be {int}")
    public void theResponseStatusCodeShouldBe(int expectedStatusCode) {
        Assert.assertEquals(expectedStatusCode, requireResponse().getStatusCode());
    }

    @Then("the category list response should be successful")
    public void theCategoryListResponseShouldBeSuccessful() {
        Assert.assertTrue(requireResponse().jsonPath().getBoolean("success"));
    }

    @Then("the category list should use the default pagination")
    public void theCategoryListShouldUseTheDefaultPagination() {
        Assert.assertEquals(1, requireResponse().jsonPath().getInt("data.page"));
        Assert.assertEquals(10, requireResponse().jsonPath().getInt("data.size"));
    }

    @Then("categories should be ordered by ID ascending")
    public void categoriesShouldBeOrderedByIdAscending() {
        List<Integer> categoryIds = requireResponse()
                .jsonPath()
                .getList("data.content.id", Integer.class);
        Assert.assertNotNull("The response should contain a category list.", categoryIds);

        for (int index = 1; index < categoryIds.size(); index++) {
            Integer previousId = categoryIds.get(index - 1);
            Integer currentId = categoryIds.get(index);
            Assert.assertNotNull("Category IDs should not be null.", previousId);
            Assert.assertNotNull("Category IDs should not be null.", currentId);
            Assert.assertTrue("Category IDs should be in ascending order.", previousId <= currentId);
        }
    }

    private Response requireResponse() {
        Assert.assertNotNull("The category list response is not available.", response);
        return response;
    }
}
