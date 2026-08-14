package tests;

import base.BaseTest;
import clients.BookingClient;
import constants.ApiConstants;
import io.qameta.allure.*;
import io.restassured.response.Response;
import models.Booking;
import org.testng.annotations.Test;
import utils.TestDataGenerator;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * DeleteBookingTest covers deletion of bookings with and without authentication.
 *
 * API note: Restful Booker returns HTTP 201 (not 204) on successful deletion.
 * This is a known quirk of the API documented in its apidoc.
 */
@Epic("Restful Booker API")
@Feature("Delete Booking")
public class DeleteBookingTest extends BaseTest {

    /** Helper method to create a fresh booking and return its ID. */
    private int createFreshBooking() {
        Booking booking = TestDataGenerator.generateRandomBooking();
        Response response = BookingClient.createBooking(booking);
        assertThat(response.getStatusCode()).isEqualTo(ApiConstants.STATUS_OK);
        return response.jsonPath().getInt(ApiConstants.FIELD_BOOKING_ID);
    }

    @Test(priority = 1, description = "Delete a booking with valid auth token returns 201")
    @Story("Delete Booking - Positive")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Create a booking, delete it with valid credentials, and verify 201 (Restful Booker convention)")
    public void testDeleteBookingWithValidToken() {
        int bookingId = createFreshBooking();

        Response deleteResponse = BookingClient.deleteBooking(bookingId, authToken);

        assertThat(deleteResponse.getStatusCode())
                .as("Delete should return 201 (Restful Booker convention for successful delete)")
                .isEqualTo(ApiConstants.STATUS_CREATED);
    }

    @Test(priority = 2, description = "Verify deleted booking returns 404 on GET")
    @Story("Delete Booking - Positive")
    @Severity(SeverityLevel.CRITICAL)
    @Description("After successfully deleting a booking, verify that GET by ID returns 404")
    public void testDeletedBookingReturns404OnGet() {
        int bookingId = createFreshBooking();

        // Delete the booking
        Response deleteResponse = BookingClient.deleteBooking(bookingId, authToken);
        assertThat(deleteResponse.getStatusCode()).isEqualTo(ApiConstants.STATUS_CREATED);

        // Attempt to get the deleted booking — should no longer exist
        Response getResponse = BookingClient.getBookingById(bookingId);

        assertThat(getResponse.getStatusCode())
                .as("Getting a deleted booking should return 404")
                .isEqualTo(ApiConstants.STATUS_NOT_FOUND);
    }

    @Test(priority = 3, description = "Delete a booking without any auth credentials returns 403")
    @Story("Delete Booking - Negative")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Attempt to delete a booking with absolutely no auth credentials and verify 403 Forbidden")
    public void testDeleteBookingWithoutAuthReturns403() {
        int bookingId = createFreshBooking();

        // Use NoAuth variant — no Cookie and no Basic auth
        Response deleteResponse = BookingClient.deleteBookingNoAuth(bookingId);

        assertThat(deleteResponse.getStatusCode())
                .as("Delete without any credentials should return 403")
                .isEqualTo(ApiConstants.STATUS_FORBIDDEN);
    }

    @Test(priority = 4, description = "Delete an already-deleted booking returns non-201")
    @Story("Delete Booking - Negative")
    @Severity(SeverityLevel.NORMAL)
    @Description("Delete a booking twice. Second attempt should fail with non-success status.")
    public void testDeleteAlreadyDeletedBooking() {
        int bookingId = createFreshBooking();

        // First delete — should succeed
        BookingClient.deleteBooking(bookingId, authToken);

        // Second delete attempt — should fail
        Response secondDelete = BookingClient.deleteBooking(bookingId, authToken);

        assertThat(secondDelete.getStatusCode())
                .as("Deleting an already-deleted booking should return non-201")
                .isNotEqualTo(ApiConstants.STATUS_CREATED);
    }

    @Test(priority = 5, description = "Multiple bookings can be deleted sequentially")
    @Story("Delete Booking - Positive")
    @Severity(SeverityLevel.NORMAL)
    @Description("Create and delete three bookings sequentially, verifying each deletion succeeds")
    public void testDeleteMultipleBookings() {
        int bookingId1 = createFreshBooking();
        int bookingId2 = createFreshBooking();
        int bookingId3 = createFreshBooking();

        assertThat(BookingClient.deleteBooking(bookingId1, authToken).getStatusCode())
                .isEqualTo(ApiConstants.STATUS_CREATED);

        assertThat(BookingClient.deleteBooking(bookingId2, authToken).getStatusCode())
                .isEqualTo(ApiConstants.STATUS_CREATED);

        assertThat(BookingClient.deleteBooking(bookingId3, authToken).getStatusCode())
                .isEqualTo(ApiConstants.STATUS_CREATED);
    }
}
