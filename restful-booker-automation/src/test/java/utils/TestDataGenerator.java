package utils;

import com.github.javafaker.Faker;
import models.Booking;
import models.BookingDates;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * TestDataGenerator provides utility methods to generate randomized,
 * realistic test data using the JavaFaker library.
 */
public class TestDataGenerator {

    private static final Logger log = LoggerFactory.getLogger(TestDataGenerator.class);
    private static final Faker faker = new Faker(new Locale("en"));

    /**
     * Generates a complete Booking object with random data.
     *
     * @return Booking instance with random valid data
     */
    public static Booking generateRandomBooking() {
        BookingDates dates = generateRandomBookingDates();

        Booking booking = Booking.builder()
                .firstname(faker.name().firstName())
                .lastname(faker.name().lastName())
                .totalprice(faker.number().numberBetween(100, 5000))
                .depositpaid(faker.bool().bool())
                .bookingdates(dates)
                .additionalneeds(faker.options().option(
                        "Breakfast", "Lunch", "Dinner", "Airport Shuttle",
                        "Car Parking", "Late Checkout", "None"))
                .build();

        log.debug("Generated booking: {} {}", booking.getFirstname(), booking.getLastname());
        return booking;
    }

    /**
     * Generates a Booking with specific first and last name.
     *
     * @param firstname First name
     * @param lastname  Last name
     * @return Booking instance with specified names
     */
    public static Booking generateBookingWithName(String firstname, String lastname) {
        BookingDates dates = generateRandomBookingDates();

        return Booking.builder()
                .firstname(firstname)
                .lastname(lastname)
                .totalprice(faker.number().numberBetween(100, 5000))
                .depositpaid(true)
                .bookingdates(dates)
                .additionalneeds("Breakfast")
                .build();
    }

    /**
     * Generates a BookingDates object with future check-in and check-out.
     *
     * @return BookingDates with valid future dates
     */
    public static BookingDates generateRandomBookingDates() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

        Calendar checkinCal = Calendar.getInstance();
        checkinCal.add(Calendar.DAY_OF_YEAR, faker.number().numberBetween(1, 30));
        Date checkinDate = checkinCal.getTime();

        Calendar checkoutCal = (Calendar) checkinCal.clone();
        checkoutCal.add(Calendar.DAY_OF_YEAR, faker.number().numberBetween(1, 14));
        Date checkoutDate = checkoutCal.getTime();

        return BookingDates.builder()
                .checkin(sdf.format(checkinDate))
                .checkout(sdf.format(checkoutDate))
                .build();
    }

    /**
     * Generates a BookingDates with specific dates.
     *
     * @param checkin  checkin date string (yyyy-MM-dd)
     * @param checkout checkout date string (yyyy-MM-dd)
     * @return BookingDates instance
     */
    public static BookingDates generateBookingDates(String checkin, String checkout) {
        return BookingDates.builder()
                .checkin(checkin)
                .checkout(checkout)
                .build();
    }

    /**
     * Generates a random first name using Faker.
     */
    public static String randomFirstName() {
        return faker.name().firstName();
    }

    /**
     * Generates a random last name using Faker.
     */
    public static String randomLastName() {
        return faker.name().lastName();
    }

    /**
     * Generates a random integer price between given range.
     */
    public static int randomPrice(int min, int max) {
        return faker.number().numberBetween(min, max);
    }
}
