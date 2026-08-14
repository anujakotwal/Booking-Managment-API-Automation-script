package clients;

import config.ConfigReader;
import constants.ApiConstants;
import io.restassured.response.Response;
import models.AuthRequest;
import models.AuthResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static io.restassured.RestAssured.given;

/**
 * AuthClient handles all operations related to authentication,
 * specifically token generation for the Restful Booker API.
 */
public class AuthClient {

    private static final Logger log = LoggerFactory.getLogger(AuthClient.class);

    /**
     * Generates and returns an authentication token using credentials from config.
     *
     * @return auth token string
     */
    public static String getToken() {
        AuthRequest authRequest = AuthRequest.builder()
                .username(ConfigReader.getUsername())
                .password(ConfigReader.getPassword())
                .build();

        log.info("Requesting auth token for user: {}", authRequest.getUsername());

        Response response = given()
                .contentType(ApiConstants.CONTENT_TYPE_JSON)
                .body(authRequest)
                .when()
                .post(ApiConstants.AUTH_ENDPOINT)
                .then()
                .statusCode(ApiConstants.STATUS_OK)
                .extract()
                .response();

        AuthResponse authResponse = response.as(AuthResponse.class);

        if (authResponse.getToken() == null || authResponse.getToken().isEmpty()) {
            log.error("Token generation failed. Reason: {}", authResponse.getReason());
            throw new RuntimeException("Authentication failed: " + authResponse.getReason());
        }

        log.info("Token generated successfully.");
        return authResponse.getToken();
    }

    /**
     * Validates auth response for negative testing scenarios.
     *
     * @param username invalid username
     * @param password invalid password
     * @return Response object for further assertions
     */
    public static Response getTokenResponse(String username, String password) {
        AuthRequest authRequest = AuthRequest.builder()
                .username(username)
                .password(password)
                .build();

        log.info("Sending auth request with username: {}", username);

        return given()
                .contentType(ApiConstants.CONTENT_TYPE_JSON)
                .body(authRequest)
                .when()
                .post(ApiConstants.AUTH_ENDPOINT)
                .then()
                .extract()
                .response();
    }
}
