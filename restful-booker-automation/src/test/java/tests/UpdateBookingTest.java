package tests;

import base.BaseTest;
import clients.BookingClient;
import constants.ApiConstants;
import io.qameta.allure.*;
import io.restassured.response.Response;
import models.Booking;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import utils.TestDataGenerator;

import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * UpdateBookingTest covers full (PUT) and partial (PATCH) update operations.
 *
 * Auth note: The public Restful Booker Heroku instance accepts either
 * a Cookie token OR HTTP Basic auth. Both are sent for authenticated calls.
 * Negative tests call the *NoAuth variants which send neither.
 */
@Epic("Restful Booker API")
@Feature("Update Booking")
public class UpdateBookingTest extends BaseTest {

    private int bookingIdForPut;
    private int bookingIdForPatch;

    @BeforeClass
    public void createBookingsForUpdate() {
        // Create booking for PUT test
        Booking bookingA = TestDataGenerator.generateRandomBooking();
        Response responseA = BookingClient.createBooking(bookingA);
        bookingIdForPut = responseA.jsonPath().getInt(ApiConstants.FIELD_BOOKING_ID);

        // Create booking for PATCH test
        Booking bookingB = TestDataGenerator.generateRandomBooking();
        Response responseB = BookingClient.createBooking(bookingB);
        bookingIdForPatch = responseB.jsonPath().getInt(ApiConstants.FIELD_BOOKING_ID);
    }

    // ─── PUT Tests ─────────────────────────────────────────────────────────

    @Test(priority = 1, description = "Full update (PUT) a booking with new data")
    @Story("Full Update (PUT)")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Perform a PUT request to fully replace a booking and verify the updated fields")
    public void testFullUpdateBookingWithPut() {
        Booking updatedBooking = TestDataGenerator.generateRandomBooking();
        updatedBooking.setFirstname("UpdatedFirst");
        updatedBooking.setLastname("UpdatedLast");

        Response response = BookingClient.updateBooking(bookingIdForPut, updatedBooking, authToken);

        assertThat(response.getStatusCode())
                .as("PUT should return 200")
                .isEqualTo(ApiConstants.STATUS_OK);

        Booking returnedBooking = response.as(Booking.class);

        assertThat(returnedBooking.getFirstname())
                .as("Firstname should be updated")
                .isEqualTo("UpdatedFirst");

        assertThat(returnedBooking.getLastname())
                .as("Lastname should be updated")
                .isEqualTo("UpdatedLast");
    }

    @Test(priority = 2, description = "Full update (PUT) and verify totalprice is changed")
    @Story("Full Update (PUT)")
    @Severity(SeverityLevel.CRITICAL)
    @Description("PUT request replaces all fields including totalprice. Verify the new price is stored.")
    public void testFullUpdateVerifyPrice() {
        Booking updatedBooking = TestDataGenerator.generateRandomBooking();
        updatedBooking.setTotalprice(9999);

        Response response = BookingClient.updateBooking(bookingIdForPut, updatedBooking, authToken);

        assertThat(response.getStatusCode()).isEqualTo(ApiConstants.STATUS_OK);

        int returnedPrice = response.jsonPath().getInt("totalprice");
        assertThat(returnedPrice)
                .as("Total price should be updated to 9999")
                .isEqualTo(9999);
    }

    @Test(priority = 3, description = "Full update (PUT) without auth returns 403")
    @Story("Full Update (PUT) - Negative")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Perform PUT with no auth credentials and verify 403 Forbidden is returned")
    public void testFullUpdateWithoutAuthReturns403() {
        Booking updatedBooking = TestDataGenerator.generateRandomBooking();

        // Use NoAuth variant — sends no Cookie and no Basic auth
        Response response = BookingClient.updateBookingNoAuth(bookingIdForPut, updatedBooking);

        assertThat(response.getStatusCode())
                .as("PUT without any auth should return 403")
                .isEqualTo(ApiConstants.STATUS_FORBIDDEN);
    }

    // ─── PATCH Tests ────────────────────────────────────────────────────────

    @Test(priority = 4, description = "Partial update (PATCH) firstname and lastname")
    @Story("Partial Update (PATCH)")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Send a PATCH request with only firstname and lastname and verify partial update")
    public void testPartialUpdateBookingWithPatch() {
        Map<String, Object> partialUpdate = new HashMap<>();
        partialUpdate.put("firstname", "PatchedFirst");
        partialUpdate.put("lastname", "PatchedLast");

        Response response = BookingClient.partialUpdateBooking(bookingIdForPatch, partialUpdate, authToken);

        assertThat(response.getStatusCode())
                .as("PATCH should return 200")
                .isEqualTo(ApiConstants.STATUS_OK);

        String returnedFirstname = response.jsonPath().getString("firstname");
        String returnedLastname  = response.jsonPath().getString("lastname");

        assertThat(returnedFirstname).isEqualTo("PatchedFirst");
        assertThat(returnedLastname).isEqualTo("PatchedLast");
    }

    @Test(priority = 5, description = "Partial update (PATCH) totalprice only")
    @Story("Partial Update (PATCH)")
    @Severity(SeverityLevel.NORMAL)
    @Description("Patch only the totalprice field and verify only that field is changed")
    public void testPartialUpdateOnlyPrice() {
        Map<String, Object> partialUpdate = new HashMap<>();
        partialUpdate.put("totalprice", 1111);

        Response response = BookingClient.partialUpdateBooking(bookingIdForPatch, partialUpdate, authToken);

        assertThat(response.getStatusCode()).isEqualTo(ApiConstants.STATUS_OK);

        int returnedPrice = response.jsonPath().getInt("totalprice");
        assertThat(returnedPrice).isEqualTo(1111);
    }

    @Test(priority = 6, description = "Partial update (PATCH) without auth returns 403")
    @Story("Partial Update (PATCH) - Negative")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Perform PATCH with no auth credentials and verify 403 Forbidden is returned")
    public void testPartialUpdateWithoutAuthReturns403() {
        Map<String, Object> partialUpdate = new HashMap<>();
        partialUpdate.put("firstname", "Unauthorized");

        // Use NoAuth variant — sends no Cookie and no Basic auth
        Response response = BookingClient.partialUpdateBookingNoAuth(bookingIdForPatch, partialUpdate);

        assertThat(response.getStatusCode())
                .as("PATCH without any auth should return 403")
                .isEqualTo(ApiConstants.STATUS_FORBIDDEN);
    }
}
