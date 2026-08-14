package utils;

import config.ConfigReader;
import constants.ApiConstants;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.specification.RequestSpecification;

/**
 * RequestSpecificationHelper builds reusable RestAssured RequestSpecification objects
 * to standardize API request configuration across all clients and tests.
 */
public class RequestSpecificationHelper {

    /**
     * Returns the default request specification with base URI,
     * content type, and accept header pre-configured.
     *
     * @return RequestSpecification with defaults
     */
    public static RequestSpecification getDefaultRequestSpec() {
        return new RequestSpecBuilder()
                .setBaseUri(ConfigReader.getBaseUrl())
                .setContentType(ApiConstants.CONTENT_TYPE_JSON)
                .addHeader(ApiConstants.ACCEPT_HEADER, ApiConstants.CONTENT_TYPE_JSON)
                .setRelaxedHTTPSValidation()
                .build();
    }

    /**
     * Returns a request specification that includes an auth token cookie.
     *
     * @param token Authentication token
     * @return RequestSpecification with auth cookie
     */
    public static RequestSpecification getAuthRequestSpec(String token) {
        return new RequestSpecBuilder()
                .setBaseUri(ConfigReader.getBaseUrl())
                .setContentType(ApiConstants.CONTENT_TYPE_JSON)
                .addHeader(ApiConstants.ACCEPT_HEADER, ApiConstants.CONTENT_TYPE_JSON)
                .addHeader(ApiConstants.COOKIE_HEADER, ApiConstants.AUTH_COOKIE_PREFIX + token)
                .setRelaxedHTTPSValidation()
                .build();
    }

    /**
     * Returns a request specification for XML content type.
     *
     * @return RequestSpecification with XML content type
     */
    public static RequestSpecification getXmlRequestSpec() {
        return new RequestSpecBuilder()
                .setBaseUri(ConfigReader.getBaseUrl())
                .setContentType(ApiConstants.CONTENT_TYPE_XML)
                .addHeader(ApiConstants.ACCEPT_HEADER, ApiConstants.CONTENT_TYPE_XML)
                .setRelaxedHTTPSValidation()
                .build();
    }
}
