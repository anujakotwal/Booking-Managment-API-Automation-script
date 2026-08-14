package constants;

/**
 * ApiConstants holds all API endpoint paths and static values
 * used throughout the test framework.
 */
public final class ApiConstants {

    private ApiConstants() {
        // Utility class - prevent instantiation
    }

    // ─── Base ──────────────────────────────────────────────────────────────
    public static final String BASE_URL          = "https://restful-booker.herokuapp.com";

    // ─── Auth Endpoints ────────────────────────────────────────────────────
    public static final String AUTH_ENDPOINT     = "/auth";

    // ─── Booking Endpoints ─────────────────────────────────────────────────
    public static final String BOOKING_ENDPOINT  = "/booking";
    public static final String BOOKING_BY_ID     = "/booking/{id}";

    // ─── Health Check ──────────────────────────────────────────────────────
    public static final String PING_ENDPOINT     = "/ping";

    // ─── HTTP Status Codes ─────────────────────────────────────────────────
    public static final int STATUS_OK            = 200;
    public static final int STATUS_CREATED       = 201;
    public static final int STATUS_NO_CONTENT    = 204;
    public static final int STATUS_BAD_REQUEST   = 400;
    public static final int STATUS_UNAUTHORIZED  = 401;
    public static final int STATUS_FORBIDDEN     = 403;
    public static final int STATUS_NOT_FOUND     = 404;
    public static final int STATUS_METHOD_NOT_ALLOWED = 405;
    public static final int STATUS_INTERNAL_ERROR= 500;

    // ─── Content Types ─────────────────────────────────────────────────────
    public static final String CONTENT_TYPE_JSON = "application/json";
    public static final String CONTENT_TYPE_XML  = "application/xml";

    // ─── Header Names ──────────────────────────────────────────────────────
    public static final String COOKIE_HEADER     = "Cookie";
    public static final String AUTH_COOKIE_PREFIX= "token=";
    public static final String ACCEPT_HEADER     = "Accept";
    public static final String CONTENT_TYPE      = "Content-Type";

    // ─── Response Field Names ──────────────────────────────────────────────
    public static final String FIELD_BOOKING_ID      = "bookingid";
    public static final String FIELD_BOOKING         = "booking";
    public static final String FIELD_TOKEN           = "token";
    public static final String FIELD_FIRSTNAME       = "firstname";
    public static final String FIELD_LASTNAME        = "lastname";
    public static final String FIELD_TOTAL_PRICE     = "totalprice";
    public static final String FIELD_DEPOSIT_PAID    = "depositpaid";
    public static final String FIELD_BOOKING_DATES   = "bookingdates";
    public static final String FIELD_CHECKIN         = "checkin";
    public static final String FIELD_CHECKOUT        = "checkout";
    public static final String FIELD_ADDITIONAL_NEEDS= "additionalneeds";

    // ─── Default Auth Credentials ──────────────────────────────────────────
    public static final String DEFAULT_USERNAME  = "admin";
    public static final String DEFAULT_PASSWORD  = "password123";

    // ─── Date Format ───────────────────────────────────────────────────────
    public static final String DATE_FORMAT       = "yyyy-MM-dd";
}
