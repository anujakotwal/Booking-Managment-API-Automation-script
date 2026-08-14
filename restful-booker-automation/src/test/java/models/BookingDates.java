package models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * BookingDates model representing the check-in and check-out dates
 * within a Booking payload.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class BookingDates {

    @JsonProperty("checkin")
    private String checkin;

    @JsonProperty("checkout")
    private String checkout;

    public BookingDates() {
    }

    public BookingDates(String checkin, String checkout) {
        this.checkin = checkin;
        this.checkout = checkout;
    }

    public String getCheckin() {
        return checkin;
    }

    public void setCheckin(String checkin) {
        this.checkin = checkin;
    }

    public String getCheckout() {
        return checkout;
    }

    public void setCheckout(String checkout) {
        this.checkout = checkout;
    }

    public static BookingDatesBuilder builder() {
        return new BookingDatesBuilder();
    }

    public static class BookingDatesBuilder {
        private String checkin;
        private String checkout;

        BookingDatesBuilder() {
        }

        public BookingDatesBuilder checkin(String checkin) {
            this.checkin = checkin;
            return this;
        }

        public BookingDatesBuilder checkout(String checkout) {
            this.checkout = checkout;
            return this;
        }

        public BookingDates build() {
            return new BookingDates(this.checkin, this.checkout);
        }
    }
}
