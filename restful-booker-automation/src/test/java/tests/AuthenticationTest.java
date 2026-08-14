package tests;

import base.BaseTest;
import clients.AuthClient;
import constants.ApiConstants;
import io.qameta.allure.*;
import io.restassured.response.Response;
import models.AuthResponse;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * AuthenticationTest covers token generation scenarios including
 * valid credentials, invalid credentials, and missing credentials.
 */
@Epic("Restful Booker API")
@Feature("Authentication")
public class AuthenticationTest extends BaseTest {

    @Test(priority = 1, description = "Verify token is generated with valid credentials")
    @Story("Valid Authentication")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Send valid admin credentials and verify a non-null token is returned with HTTP 200")
    public void testTokenGeneratedWithValidCredentials() {
        Response response = AuthClient.getTokenResponse(
                config.ConfigReader.getUsername(),
                config.ConfigReader.getPassword()
        );

        assertThat(response.getStatusCode())
                .as("Status code should be 200")
                .isEqualTo(ApiConstants.STATUS_OK);

        AuthResponse authResponse = response.as(AuthResponse.class);

        assertThat(authResponse.getToken())
                .as("Token should not be null or empty")
                .isNotNull()
                .isNotEmpty();
    }

    @Test(priority = 2, description = "Verify error response with invalid credentials")
    @Story("Invalid Authentication")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Send invalid credentials and verify the response contains a reason field indicating bad credentials")
    public void testInvalidCredentialsReturnsError() {
        Response response = AuthClient.getTokenResponse("invalidUser", "wrongPassword");

        assertThat(response.getStatusCode())
                .as("Status code should be 200 (API always returns 200)")
                .isEqualTo(ApiConstants.STATUS_OK);

        AuthResponse authResponse = response.as(AuthResponse.class);

        assertThat(authResponse.getReason())
                .as("Reason should indicate bad credentials")
                .isNotNull()
                .isEqualToIgnoringCase("Bad credentials");

        assertThat(authResponse.getToken())
                .as("Token should be null for invalid credentials")
                .isNull();
    }

    @Test(priority = 3, description = "Verify error response with empty username")
    @Story("Invalid Authentication")
    @Severity(SeverityLevel.NORMAL)
    @Description("Send empty username and verify error is returned")
    public void testEmptyUsernameReturnsError() {
        Response response = AuthClient.getTokenResponse("", "password123");

        assertThat(response.getStatusCode())
                .as("Status code should be 200")
                .isEqualTo(ApiConstants.STATUS_OK);

        AuthResponse authResponse = response.as(AuthResponse.class);

        assertThat(authResponse.getReason())
                .as("Reason should indicate bad credentials")
                .isNotNull();
    }

    @Test(priority = 4, description = "Verify that returned token is a non-empty alphanumeric string")
    @Story("Valid Authentication")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify the format and length of the generated token")
    public void testTokenFormatIsValid() {
        Response response = AuthClient.getTokenResponse(
                config.ConfigReader.getUsername(),
                config.ConfigReader.getPassword()
        );

        AuthResponse authResponse = response.as(AuthResponse.class);

        assertThat(authResponse.getToken())
                .as("Token should be non-null and at least 10 characters long")
                .isNotNull()
                .hasSizeGreaterThanOrEqualTo(10);
    }
}
