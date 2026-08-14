package clients;

import config.ConfigReader;
import constants.ApiConstants;
import io.restassured.response.Response;
import models.Booking;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Base64;

import static io.restassured.RestAssured.given;

/**
 * BookingClient provides all API operations for the /booking endpoint.
 *
 * Auth strategy note:
 * Restful Booker accepts EITHER a Cookie token OR HTTP Basic auth.
 * The public Heroku instance sometimes rejects Cookie-only auth due to
 * session expiry. We send BOTH headers for authenticated calls.
 *
 * For negative (unauthenticated) tests, use the *NoAuth variants which
 * intentionally omit all credentials.
 */
public class BookingClient {

    private static final Logger log = LoggerFactory.getLogger(BookingClient.class);

    /** Builds a Basic auth header value from config credentials. */
    private static String basicAuthHeader() {
        String creds = ConfigReader.getUsername() + ":" + ConfigReader.getPassword();
        return "Basic " + Base64.getEncoder().encodeToString(creds.getBytes());
    }

    // ─── CREATE ────────────────────────────────────────────────────────────

    /**
     * Creates a new booking. No auth required.
     */
    public static Response createBooking(Booking booking) {
        log.info("Creating booking for: {} {}", booking.getFirstname(), booking.getLastname());
        return given()
                .contentType(ApiConstants.CONTENT_TYPE_JSON)
                .accept(ApiConstants.CONTENT_TYPE_JSON)
                .body(booking)
                .when()
                .post(ApiConstants.BOOKING_ENDPOINT)
                .then()
                .extract()
                .response();
    }

    // ─── GET ALL ───────────────────────────────────────────────────────────

    /** Retrieves all booking IDs. */
    public static Response getAllBookings() {
        log.info("Fetching all bookings");
        return given()
                .accept(ApiConstants.CONTENT_TYPE_JSON)
                .when()
                .get(ApiConstants.BOOKING_ENDPOINT)
                .then()
                .extract()
                .response();
    }

    /** Retrieves bookings filtered by firstname and lastname. */
    public static Response getBookingsByName(String firstname, String lastname) {
        log.info("Fetching bookings by name: {} {}", firstname, lastname);
        return given()
                .accept(ApiConstants.CONTENT_TYPE_JSON)
                .queryParam("firstname", firstname)
                .queryParam("lastname", lastname)
                .when()
                .get(ApiConstants.BOOKING_ENDPOINT)
                .then()
                .extract()
                .response();
    }

    // ─── GET BY ID ─────────────────────────────────────────────────────────

    /** Retrieves a single booking by its ID. */
    public static Response getBookingById(int bookingId) {
        log.info("Fetching booking with ID: {}", bookingId);
        return given()
                .accept(ApiConstants.CONTENT_TYPE_JSON)
                .pathParam("id", bookingId)
                .when()
                .get(ApiConstants.BOOKING_BY_ID)
                .then()
                .extract()
                .response();
    }

    // ─── UPDATE (PUT) — AUTHENTICATED ──────────────────────────────────────

    /**
     * Fully updates a booking using PUT with valid credentials.
     * Sends both Cookie token and Basic auth for Heroku compatibility.
     */
    public static Response updateBooking(int bookingId, Booking booking, String token) {
        log.info("Updating (PUT) booking ID: {} with valid auth", bookingId);
        return given()
                .contentType(ApiConstants.CONTENT_TYPE_JSON)
                .accept(ApiConstants.CONTENT_TYPE_JSON)
                .header(ApiConstants.COOKIE_HEADER, ApiConstants.AUTH_COOKIE_PREFIX + token)
                .header("Authorization", basicAuthHeader())
                .pathParam("id", bookingId)
                .body(booking)
                .when()
                .put(ApiConstants.BOOKING_BY_ID)
                .then()
                .extract()
                .response();
    }

    /**
     * Fully updates a booking using PUT with NO auth.
     * Used for negative test scenarios expecting 403.
     */
    public static Response updateBookingNoAuth(int bookingId, Booking booking) {
        log.info("Updating (PUT) booking ID: {} with NO auth (negative test)", bookingId);
        return given()
                .contentType(ApiConstants.CONTENT_TYPE_JSON)
                .accept(ApiConstants.CONTENT_TYPE_JSON)
                .pathParam("id", bookingId)
                .body(booking)
                .when()
                .put(ApiConstants.BOOKING_BY_ID)
                .then()
                .extract()
                .response();
    }

    // ─── PARTIAL UPDATE (PATCH) — AUTHENTICATED ───────────────────────────

    /**
     * Partially updates a booking using PATCH with valid credentials.
     */
    public static Response partialUpdateBooking(int bookingId, Object partialBody, String token) {
        log.info("Partially updating (PATCH) booking ID: {} with valid auth", bookingId);
        return given()
                .contentType(ApiConstants.CONTENT_TYPE_JSON)
                .accept(ApiConstants.CONTENT_TYPE_JSON)
                .header(ApiConstants.COOKIE_HEADER, ApiConstants.AUTH_COOKIE_PREFIX + token)
                .header("Authorization", basicAuthHeader())
                .pathParam("id", bookingId)
                .body(partialBody)
                .when()
                .patch(ApiConstants.BOOKING_BY_ID)
                .then()
                .extract()
                .response();
    }

    /**
     * Partially updates a booking using PATCH with NO auth.
     * Used for negative test scenarios expecting 403.
     */
    public static Response partialUpdateBookingNoAuth(int bookingId, Object partialBody) {
        log.info("Partially updating (PATCH) booking ID: {} with NO auth (negative test)", bookingId);
        return given()
                .contentType(ApiConstants.CONTENT_TYPE_JSON)
                .accept(ApiConstants.CONTENT_TYPE_JSON)
                .pathParam("id", bookingId)
                .body(partialBody)
                .when()
                .patch(ApiConstants.BOOKING_BY_ID)
                .then()
                .extract()
                .response();
    }

    // ─── DELETE — AUTHENTICATED ────────────────────────────────────────────

    /**
     * Deletes a booking by ID with valid credentials.
     */
    public static Response deleteBooking(int bookingId, String token) {
        log.info("Deleting booking ID: {} with valid auth", bookingId);
        return given()
                .contentType(ApiConstants.CONTENT_TYPE_JSON)
                .header(ApiConstants.COOKIE_HEADER, ApiConstants.AUTH_COOKIE_PREFIX + token)
                .header("Authorization", basicAuthHeader())
                .pathParam("id", bookingId)
                .when()
                .delete(ApiConstants.BOOKING_BY_ID)
                .then()
                .extract()
                .response();
    }

    /**
     * Deletes a booking by ID with NO auth.
     * Used for negative test scenarios expecting 403.
     */
    public static Response deleteBookingNoAuth(int bookingId) {
        log.info("Deleting booking ID: {} with NO auth (negative test)", bookingId);
        return given()
                .contentType(ApiConstants.CONTENT_TYPE_JSON)
                .pathParam("id", bookingId)
                .when()
                .delete(ApiConstants.BOOKING_BY_ID)
                .then()
                .extract()
                .response();
    }
}
