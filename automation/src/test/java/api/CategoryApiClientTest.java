package api;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;

public class CategoryApiClientTest {
    @Test
    public void loginAsAdminReturnsNonBlankToken() {
        String token = new CategoryApiClient().loginAsAdmin();

        assertNotNull("Admin login should return a token.", token);
        assertFalse("Admin login should return a non-blank token.", token.isBlank());
    }
}
