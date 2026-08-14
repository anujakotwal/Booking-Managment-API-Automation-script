package base;

import clients.AuthClient;
import config.ConfigReader;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeSuite;
import utils.RequestSpecificationHelper;

/**
 * Base Test class that sets up global RestAssured configuration,
 * authentication token, and logging for all test classes.
 */
public class BaseTest {

    private static final Logger log = LoggerFactory.getLogger(BaseTest.class);

    protected static String authToken;

    @BeforeSuite(alwaysRun = true)
    public void globalSetUp() {
        log.info("========== Initializing Test Suite ==========");

        // Set base URI from config
        RestAssured.baseURI = ConfigReader.getBaseUrl();
        log.info("Base URI set to: {}", RestAssured.baseURI);

        // Attach global filters: Allure + console logging
        RestAssured.filters(
                new AllureRestAssured(),
                new RequestLoggingFilter(),
                new ResponseLoggingFilter()
        );

        // Set global request specification
        RestAssured.requestSpecification = RequestSpecificationHelper.getDefaultRequestSpec();

        // Obtain authentication token
        log.info("Generating authentication token...");
        authToken = AuthClient.getToken();
        log.info("Auth token acquired: {}", authToken);

        log.info("========== Suite Setup Complete ==========");
    }

    @AfterSuite(alwaysRun = true)
    public void globalTearDown() {
        log.info("========== Test Suite Execution Completed ==========");
        RestAssured.reset();
    }
}
