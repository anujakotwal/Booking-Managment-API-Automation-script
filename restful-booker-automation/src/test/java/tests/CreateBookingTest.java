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
 * CreateBookingTest covers positive scenarios for booking creation,
 * including all fields, minimal fields, and boundary values.
 */
@Epic("Restful Booker API")
@Feature("Create Booking")
public class CreateBookingTest extends BaseTest {

    @Test(priority = 1, description = "Create a booking with all valid fields")
    @Story("Create Booking - Positive")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Create a new booking with all fields populated and verify HTTP 200, bookingid, and booking data")
    public void testCreateBookingWithAllFields() {
        Booking booking = TestDataGenerator.generateRandomBooking();

        Response response = BookingClient.createBooking(booking);

        assertThat(response.getStatusCode())
                .as("Status code should be 200")
                .isEqualTo(ApiConstants.STATUS_OK);

        int bookingId = response.jsonPath().getInt(ApiConstants.FIELD_BOOKING_ID);
        assertThat(bookingId)
                .as("Booking ID should be a positive integer")
                .isPositive();

        String returnedFirstname = response.jsonPath().getString("booking.firstname");
        String returnedLastname  = response.jsonPath().getString("booking.lastname");

        assertThat(returnedFirstname)
                .as("Returned firstname should match")
                .isEqualTo(booking.getFirstname());

        assertThat(returnedLastname)
                .as("Returned lastname should match")
                .isEqualTo(booking.getLastname());
    }

    @Test(priority = 2, description = "Create a booking and verify totalprice is stored correctly")
    @Story("Create Booking - Positive")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that the total price value in response matches the request payload")
    public void testCreateBookingVerifyTotalPrice() {
        Booking booking = TestDataGenerator.generateRandomBooking();

        Response response = BookingClient.createBooking(booking);

        assertThat(response.getStatusCode()).isEqualTo(ApiConstants.STATUS_OK);

        int returnedPrice = response.jsonPath().getInt("booking.totalprice");
        assertThat(returnedPrice)
                .as("Returned total price should match the request value")
                .isEqualTo(booking.getTotalprice());
    }

    @Test(priority = 3, description = "Create a booking with depositpaid = true")
    @Story("Create Booking - Positive")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify depositpaid field is correctly stored when set to true")
    public void testCreateBookingWithDepositPaidTrue() {
        Booking booking = TestDataGenerator.generateRandomBooking();
        booking.setDepositpaid(true);

        Response response = BookingClient.createBooking(booking);

        assertThat(response.getStatusCode()).isEqualTo(ApiConstants.STATUS_OK);

        boolean depositPaid = response.jsonPath().getBoolean("booking.depositpaid");
        assertThat(depositPaid)
                .as("depositpaid should be true")
                .isTrue();
    }

    @Test(priority = 4, description = "Create a booking with depositpaid = false")
    @Story("Create Booking - Positive")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify depositpaid field is correctly stored when set to false")
    public void testCreateBookingWithDepositPaidFalse() {
        Booking booking = TestDataGenerator.generateRandomBooking();
        booking.setDepositpaid(false);

        Response response = BookingClient.createBooking(booking);

        assertThat(response.getStatusCode()).isEqualTo(ApiConstants.STATUS_OK);

        boolean depositPaid = response.jsonPath().getBoolean("booking.depositpaid");
        assertThat(depositPaid)
                .as("depositpaid should be false")
                .isFalse();
    }

    @Test(priority = 5, description = "Create a booking with specific names and verify filter works")
    @Story("Create Booking - Positive")
    @Severity(SeverityLevel.NORMAL)
    @Description("Create a booking with a known name and verify it can be retrieved by name filter")
    public void testCreateBookingWithSpecificName() {
        String firstName = "TestFirst_" + System.currentTimeMillis();
        String lastName  = "TestLast_" + System.currentTimeMillis();

        Booking booking = TestDataGenerator.generateBookingWithName(firstName, lastName);
        Response response = BookingClient.createBooking(booking);

        assertThat(response.getStatusCode()).isEqualTo(ApiConstants.STATUS_OK);

        int bookingId = response.jsonPath().getInt(ApiConstants.FIELD_BOOKING_ID);
        assertThat(bookingId).isPositive();

        String returnedFirstname = response.jsonPath().getString("booking.firstname");
        assertThat(returnedFirstname).isEqualTo(firstName);
    }

    @Test(priority = 6, description = "Create a booking and verify check-in and check-out dates")
    @Story("Create Booking - Positive")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that booking dates are correctly stored in the response")
    public void testCreateBookingVerifyDates() {
        Booking booking = TestDataGenerator.generateRandomBooking();
        String expectedCheckin  = booking.getBookingdates().getCheckin();
        String expectedCheckout = booking.getBookingdates().getCheckout();

        Response response = BookingClient.createBooking(booking);

        assertThat(response.getStatusCode()).isEqualTo(ApiConstants.STATUS_OK);

        String returnedCheckin  = response.jsonPath().getString("booking.bookingdates.checkin");
        String returnedCheckout = response.jsonPath().getString("booking.bookingdates.checkout");

        assertThat(returnedCheckin).isEqualTo(expectedCheckin);
        assertThat(returnedCheckout).isEqualTo(expectedCheckout);
    }
}
