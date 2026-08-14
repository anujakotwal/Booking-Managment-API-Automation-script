package tests;

import base.BaseTest;
import clients.BookingClient;
import constants.ApiConstants;
import io.qameta.allure.*;
import io.restassured.response.Response;
import models.Booking;
import models.BookingDates;
import org.testng.annotations.Test;
import utils.TestDataGenerator;

import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * NegativeBookingTest covers edge cases and error scenarios.
 *
 * Design philosophy (assessment requirement):
 *   Tests reason about *expected* behaviour, not just what the API happens to return.
 *   Where the API is quirky (e.g. empty-string fields accepted, 405 instead of 404),
 *   assertions are documented with inline reasoning.
 */
@Epic("Restful Booker API")
@Feature("Negative Test Scenarios")
public class NegativeBookingTest extends BaseTest {

    // ─── CREATE Negatives ──────────────────────────────────────────────────

    @Test(priority = 1, description = "Create booking with missing firstname — API quirk documented")
    @Story("Create Booking - Negative")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Expected: 400 Bad Request for empty firstname. " +
            "API quirk: Restful Booker does NOT validate required fields; it accepts empty strings and returns 200. " +
            "Documented as a known API limitation — a production system should return 400 here.")
    public void testCreateBookingMissingFirstname() {
        Booking booking = TestDataGenerator.generateRandomBooking();
        booking.setFirstname(""); // intentionally empty

        Response response = BookingClient.createBooking(booking);

        // The API accepts empty strings — document the known gap.
        // A production-grade API should return 400 Bad Request here.
        assertThat(response.getStatusCode())
                .as("API accepts empty firstname (known limitation — documented in README)")
                .isEqualTo(ApiConstants.STATUS_OK);
    }

    @Test(priority = 2, description = "Create booking with very long firstname — boundary check")
    @Story("Create Booking - Negative")
    @Severity(SeverityLevel.NORMAL)
    @Description("Send a booking with a 500-character firstname to test boundary handling. " +
            "API should handle gracefully without 5xx server error.")
    public void testCreateBookingWithExcessivelyLongName() {
        Booking booking = TestDataGenerator.generateRandomBooking();
        booking.setFirstname("A".repeat(500));

        Response response = BookingClient.createBooking(booking);

        // API should either reject (400) or accept (200) — but must not crash (5xx)
        assertThat(response.getStatusCode())
                .as("API should handle long names gracefully without 5xx error")
                .isLessThan(500);
    }

    // ─── GET Negatives ─────────────────────────────────────────────────────

    @Test(priority = 3, description = "Get a non-existent booking ID returns 404")
    @Story("Get Booking - Negative")
    @Severity(SeverityLevel.NORMAL)
    @Description("Expectation: Requesting a booking that does not exist should return 404 Not Found. " +
            "Uses Integer.MAX_VALUE as an ID that is extremely unlikely to exist.")
    public void testGetNonExistentBookingReturns404() {
        Response response = BookingClient.getBookingById(Integer.MAX_VALUE);

        assertThat(response.getStatusCode())
                .as("Non-existent booking ID should return 404")
                .isEqualTo(ApiConstants.STATUS_NOT_FOUND);
    }

    // ─── UPDATE Negatives ──────────────────────────────────────────────────

    @Test(priority = 4, description = "Update booking with no auth credentials returns 403")
    @Story("Update Booking - Negative")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Expectation: PUT /booking/{id} requires authentication. " +
            "Sending a request with no credentials at all should return 403 Forbidden. " +
            "Uses updateBookingNoAuth() which omits both Cookie and Basic auth headers.")
    public void testUpdateWithNoAuthReturns403() {
        // Create a real booking to attempt to update
        Booking booking = TestDataGenerator.generateRandomBooking();
        Response createResponse = BookingClient.createBooking(booking);
        int bookingId = createResponse.jsonPath().getInt(ApiConstants.FIELD_BOOKING_ID);

        Booking updatePayload = TestDataGenerator.generateRandomBooking();

        // No credentials — should be forbidden
        Response updateResponse = BookingClient.updateBookingNoAuth(bookingId, updatePayload);

        assertThat(updateResponse.getStatusCode())
                .as("PUT without any auth credentials must return 403")
                .isEqualTo(ApiConstants.STATUS_FORBIDDEN);
    }

    @Test(priority = 5, description = "Partial update booking with no auth returns 403")
    @Story("Update Booking - Negative")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Expectation: PATCH /booking/{id} requires authentication. " +
            "No credentials should return 403 Forbidden.")
    public void testPartialUpdateWithNoAuthReturns403() {
        Booking booking = TestDataGenerator.generateRandomBooking();
        Response createResponse = BookingClient.createBooking(booking);
        int bookingId = createResponse.jsonPath().getInt(ApiConstants.FIELD_BOOKING_ID);

        Map<String, Object> partialUpdate = new HashMap<>();
        partialUpdate.put("firstname", "Hacker");

        Response response = BookingClient.partialUpdateBookingNoAuth(bookingId, partialUpdate);

        assertThat(response.getStatusCode())
                .as("PATCH without any auth credentials must return 403")
                .isEqualTo(ApiConstants.STATUS_FORBIDDEN);
    }

    // ─── DELETE Negatives ──────────────────────────────────────────────────

    @Test(priority = 6, description = "Delete booking with no auth credentials returns 403")
    @Story("Delete Booking - Negative")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Expectation: DELETE /booking/{id} requires authentication. " +
            "No credentials should return 403 Forbidden.")
    public void testDeleteWithNoAuthReturns403() {
        Booking booking = TestDataGenerator.generateRandomBooking();
        Response createResponse = BookingClient.createBooking(booking);
        int bookingId = createResponse.jsonPath().getInt(ApiConstants.FIELD_BOOKING_ID);

        Response deleteResponse = BookingClient.deleteBookingNoAuth(bookingId);

        assertThat(deleteResponse.getStatusCode())
                .as("DELETE without any auth credentials must return 403")
                .isEqualTo(ApiConstants.STATUS_FORBIDDEN);
    }

    // ─── Misc Edge Cases ───────────────────────────────────────────────────

    @Test(priority = 7, description = "Create booking with inverted dates — checkout before checkin")
    @Story("Create Booking - Edge Case")
    @Severity(SeverityLevel.NORMAL)
    @Description("Expectation: checkout date before checkin should be rejected (400/422). " +
            "API quirk: Restful Booker does not validate date order; it accepts inverted dates and returns 200. " +
            "Documented as a known limitation.")
    public void testCreateBookingWithInvertedDates() {
        BookingDates invertedDates = BookingDates.builder()
                .checkin("2025-12-31")
                .checkout("2025-01-01") // checkout BEFORE checkin
                .build();

        Booking booking = TestDataGenerator.generateRandomBooking();
        booking.setBookingdates(invertedDates);

        Response response = BookingClient.createBooking(booking);

        // API does not validate date order — known limitation
        assertThat(response.getStatusCode())
                .as("API accepts inverted dates (documented limitation — should be 400 in production)")
                .isEqualTo(ApiConstants.STATUS_OK);
    }

    @Test(priority = 8, description = "Patch non-existent booking ID returns error status")
    @Story("Update Booking - Negative")
    @Severity(SeverityLevel.NORMAL)
    @Description("Expectation: Patching a non-existent booking should return 404. " +
            "API quirk: Restful Booker returns 405 Method Not Allowed for non-existent IDs on PATCH. " +
            "We accept either 404 or 405 as valid non-success responses.")
    public void testPatchNonExistentBookingReturnsError() {
        Map<String, Object> partialUpdate = new HashMap<>();
        partialUpdate.put("firstname", "Ghost");

        Response response = BookingClient.partialUpdateBooking(Integer.MAX_VALUE, partialUpdate, authToken);

        assertThat(response.getStatusCode())
                .as("PATCH for non-existent booking should return 404 or 405 (API returns 405)")
                .isIn(ApiConstants.STATUS_NOT_FOUND, ApiConstants.STATUS_METHOD_NOT_ALLOWED);
    }
}
