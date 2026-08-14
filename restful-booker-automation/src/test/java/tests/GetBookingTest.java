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

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * GetBookingTest covers retrieval of bookings by ID, listing all bookings,
 * and filtering by name and date.
 */
@Epic("Restful Booker API")
@Feature("Get Booking")
public class GetBookingTest extends BaseTest {

    private int createdBookingId;
    private Booking createdBooking;

    @BeforeClass
    public void createTestBooking() {
        createdBooking = TestDataGenerator.generateRandomBooking();
        Response response = BookingClient.createBooking(createdBooking);
        createdBookingId = response.jsonPath().getInt(ApiConstants.FIELD_BOOKING_ID);
    }

    @Test(priority = 1, description = "Get all booking IDs and verify list is not empty")
    @Story("Get All Bookings")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Retrieve all bookings and verify the response contains a non-empty list of booking IDs")
    public void testGetAllBookingsReturnsNonEmptyList() {
        Response response = BookingClient.getAllBookings();

        assertThat(response.getStatusCode())
                .as("Status code should be 200")
                .isEqualTo(ApiConstants.STATUS_OK);

        List<Integer> bookingIds = response.jsonPath().getList("bookingid");
        assertThat(bookingIds)
                .as("Booking list should not be empty")
                .isNotEmpty();
    }

    @Test(priority = 2, description = "Get a specific booking by ID")
    @Story("Get Booking By ID")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Retrieve the previously created booking by its ID and verify the response fields match")
    public void testGetBookingById() {
        Response response = BookingClient.getBookingById(createdBookingId);

        assertThat(response.getStatusCode())
                .as("Status code should be 200")
                .isEqualTo(ApiConstants.STATUS_OK);

        Booking returnedBooking = response.as(Booking.class);

        assertThat(returnedBooking.getFirstname())
                .isEqualTo(createdBooking.getFirstname());

        assertThat(returnedBooking.getLastname())
                .isEqualTo(createdBooking.getLastname());

        assertThat(returnedBooking.getTotalprice())
                .isEqualTo(createdBooking.getTotalprice());
    }

    @Test(priority = 3, description = "Verify booking checkin and checkout dates in retrieved booking")
    @Story("Get Booking By ID")
    @Severity(SeverityLevel.NORMAL)
    @Description("Retrieve a booking and verify its dates match what was submitted during creation")
    public void testGetBookingVerifyDates() {
        Response response = BookingClient.getBookingById(createdBookingId);

        assertThat(response.getStatusCode()).isEqualTo(ApiConstants.STATUS_OK);

        String checkin  = response.jsonPath().getString("bookingdates.checkin");
        String checkout = response.jsonPath().getString("bookingdates.checkout");

        assertThat(checkin).isEqualTo(createdBooking.getBookingdates().getCheckin());
        assertThat(checkout).isEqualTo(createdBooking.getBookingdates().getCheckout());
    }

    @Test(priority = 4, description = "Get bookings filtered by firstname and lastname")
    @Story("Get Bookings By Filter")
    @Severity(SeverityLevel.NORMAL)
    @Description("Create a booking with known names, filter by those names, and verify the booking ID appears in results")
    public void testGetBookingsByName() {
        String firstName = "FilterFirst_" + System.currentTimeMillis();
        String lastName  = "FilterLast_" + System.currentTimeMillis();

        Booking namedBooking = TestDataGenerator.generateBookingWithName(firstName, lastName);
        Response createResponse = BookingClient.createBooking(namedBooking);
        int namedBookingId = createResponse.jsonPath().getInt(ApiConstants.FIELD_BOOKING_ID);

        Response filterResponse = BookingClient.getBookingsByName(firstName, lastName);

        assertThat(filterResponse.getStatusCode()).isEqualTo(ApiConstants.STATUS_OK);

        List<Integer> bookingIds = filterResponse.jsonPath().getList("bookingid");
        assertThat(bookingIds)
                .as("The created booking ID should appear in filter results")
                .contains(namedBookingId);
    }

    @Test(priority = 5, description = "Get a non-existent booking ID returns 404")
    @Story("Get Booking By ID - Negative")
    @Severity(SeverityLevel.NORMAL)
    @Description("Request a booking with an ID that does not exist and verify 404 is returned")
    public void testGetNonExistentBookingReturns404() {
        Response response = BookingClient.getBookingById(999999999);

        assertThat(response.getStatusCode())
                .as("Non-existent booking should return 404")
                .isEqualTo(ApiConstants.STATUS_NOT_FOUND);
    }
}
