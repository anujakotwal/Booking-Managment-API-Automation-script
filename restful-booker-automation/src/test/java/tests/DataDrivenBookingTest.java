package tests;

import base.BaseTest;
import clients.BookingClient;
import constants.ApiConstants;
import io.qameta.allure.*;
import io.restassured.response.Response;
import models.Booking;
import models.BookingDates;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * DataDrivenBookingTest demonstrates parameterized / data-driven testing
 * for the create booking scenario using TestNG @DataProvider.
 *
 * Each row in the data provider represents a distinct variation of a booking,
 * allowing the same test logic to run against multiple inputs without duplication.
 *
 * Also includes JSON Schema validation for response structure correctness.
 */
@Epic("Restful Booker API")
@Feature("Data-Driven Create Booking")
public class DataDrivenBookingTest extends BaseTest {

    /**
     * Provides multiple booking scenarios as test input:
     * { firstname, lastname, totalPrice, depositPaid, checkin, checkout, additionalNeeds }
     */
    @DataProvider(name = "bookingVariations")
    public Object[][] bookingVariations() {
        return new Object[][] {
            // Standard booking — deposit paid, with breakfast
            { "Alice",   "Smith",   250,  true,  "2026-09-01", "2026-09-05", "Breakfast"       },
            // Budget booking — no deposit, no extras
            { "Bob",     "Jones",   99,   false, "2026-10-10", "2026-10-12", null               },
            // Premium booking — high price, long stay, late checkout
            { "Charlie", "Brown",   4999, true,  "2026-11-01", "2026-11-15", "Late Checkout"   },
            // Minimal — cheapest valid price
            { "Diana",   "Prince",  1,    false, "2026-12-24", "2026-12-25", "Airport Shuttle" },
            // Long names — boundary test
            { "Alexander", "Vanderbilt", 750, true, "2027-01-10", "2027-01-20", "Dinner"       },
        };
    }

    @Test(
        dataProvider  = "bookingVariations",
        description   = "Data-driven: create booking with varied inputs and assert all fields match"
    )
    @Story("Parameterized Create Booking")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Creates a booking for each data row and verifies: " +
            "HTTP 200, bookingid returned, all submitted fields reflected in response")
    public void testCreateBookingParameterized(
            String firstname,
            String lastname,
            int    totalPrice,
            boolean depositPaid,
            String checkin,
            String checkout,
            String additionalNeeds) {

        BookingDates dates = BookingDates.builder()
                .checkin(checkin)
                .checkout(checkout)
                .build();

        Booking booking = Booking.builder()
                .firstname(firstname)
                .lastname(lastname)
                .totalprice(totalPrice)
                .depositpaid(depositPaid)
                .bookingdates(dates)
                .additionalneeds(additionalNeeds)
                .build();

        Response response = BookingClient.createBooking(booking);

        // ── Status ──────────────────────────────────────────────────────────
        assertThat(response.getStatusCode())
                .as("Status should be 200 for: %s %s", firstname, lastname)
                .isEqualTo(ApiConstants.STATUS_OK);

        // ── Booking ID returned ──────────────────────────────────────────────
        int bookingId = response.jsonPath().getInt(ApiConstants.FIELD_BOOKING_ID);
        assertThat(bookingId)
                .as("bookingid must be a positive integer")
                .isPositive();

        // ── Fields match payload ─────────────────────────────────────────────
        assertThat(response.jsonPath().getString("booking.firstname"))
                .as("firstname mismatch")
                .isEqualTo(firstname);

        assertThat(response.jsonPath().getString("booking.lastname"))
                .as("lastname mismatch")
                .isEqualTo(lastname);

        assertThat(response.jsonPath().getInt("booking.totalprice"))
                .as("totalprice mismatch")
                .isEqualTo(totalPrice);

        assertThat(response.jsonPath().getBoolean("booking.depositpaid"))
                .as("depositpaid mismatch")
                .isEqualTo(depositPaid);

        assertThat(response.jsonPath().getString("booking.bookingdates.checkin"))
                .as("checkin date mismatch")
                .isEqualTo(checkin);

        assertThat(response.jsonPath().getString("booking.bookingdates.checkout"))
                .as("checkout date mismatch")
                .isEqualTo(checkout);
    }

    // ── JSON Schema Validation ───────────────────────────────────────────────

    @Test(priority = 10, description = "Schema validation: POST /booking response matches defined JSON schema")
    @Story("Schema Validation")
    @Severity(SeverityLevel.NORMAL)
    @Description("Validates the complete structure of the create booking response against " +
            "the JSON Schema defined in create-booking-response-schema.json")
    public void testCreateBookingResponseSchema() {
        Booking booking = Booking.builder()
                .firstname("Schema")
                .lastname("Tester")
                .totalprice(500)
                .depositpaid(true)
                .bookingdates(BookingDates.builder()
                        .checkin("2026-09-01")
                        .checkout("2026-09-10")
                        .build())
                .additionalneeds("Breakfast")
                .build();

        Response response = BookingClient.createBooking(booking);

        assertThat(response.getStatusCode()).isEqualTo(ApiConstants.STATUS_OK);

        // Validate entire response body against the JSON schema
        response.then()
                .assertThat()
                .body(matchesJsonSchemaInClasspath("schemas/create-booking-response-schema.json"));
    }

    @Test(priority = 11, description = "Schema validation: GET /booking/{id} response matches defined JSON schema")
    @Story("Schema Validation")
    @Severity(SeverityLevel.NORMAL)
    @Description("Validates the GET booking response structure against get-booking-response-schema.json")
    public void testGetBookingResponseSchema() {
        // Create a booking first
        Booking booking = Booking.builder()
                .firstname("GetSchema")
                .lastname("Validator")
                .totalprice(300)
                .depositpaid(false)
                .bookingdates(BookingDates.builder()
                        .checkin("2026-10-01")
                        .checkout("2026-10-05")
                        .build())
                .additionalneeds("Dinner")
                .build();

        Response createResponse = BookingClient.createBooking(booking);
        int bookingId = createResponse.jsonPath().getInt(ApiConstants.FIELD_BOOKING_ID);

        // Retrieve and validate schema
        Response getResponse = BookingClient.getBookingById(bookingId);

        assertThat(getResponse.getStatusCode()).isEqualTo(ApiConstants.STATUS_OK);

        getResponse.then()
                .assertThat()
                .body(matchesJsonSchemaInClasspath("schemas/get-booking-response-schema.json"));
    }
}
