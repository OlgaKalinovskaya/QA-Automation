package com.test.qa.automation;

import com.microsoft.playwright.*;
import com.microsoft.playwright.assertions.LocatorAssertions;
import com.microsoft.playwright.options.AriaRole;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.mockito.internal.util.StringUtil.join;

public class FlightBookingTest {
    private static final String BOOKINGFORM_URL = "https://www.qapractice.com/flight-booking-scenarios";
    private static Playwright playwright;
    private static Browser browser;

    @BeforeAll
    static void launchBrowser() {
        playwright = Playwright.create();
        browser = playwright.chromium().launch(
                new BrowserType.LaunchOptions()
                        .setHeadless(false)
                        .setSlowMo(3000));
    }

    @AfterAll
    static void closeBrowser() {
        if (browser != null) {
            browser.close();
        }
        if (playwright != null) {
            playwright.close();
        }
    }

    @Test
    void userCanBookingFlyTicket() {
        LocalDate today = LocalDate.now();

        String departureDate = today.plusDays(30).toString();
        String returnDate = today.plusDays(37).toString();
        String passengerName = "Iren Adler";
        String passengerEmail = "IrenA@exemple.com";
        String passengerPhone = "+1555111000";
        String cardNumber = "4111 1111 1111 1111";
        String cardExpiryDate = "12/30";
        String cardCVV = "456";

        try (BrowserContext context = browser.newContext()) {
            Page page = context.newPage();
            page.navigate(BOOKINGFORM_URL);
            page.getByTestId("flight-from").selectOption("New York");
            page.getByTestId("flight-to").selectOption("Paris");
            page.getByTestId("flight-departure-date").fill(departureDate);
            page.getByTestId("flight-return-date").fill(returnDate);
            page.getByTestId("flight-passengers").fill("1");
            page.getByTestId("flight-class").selectOption("Business");
            page.getByTestId("flight-search").click();
            page.getByTestId("flight-select-GW100").click();
            page.getByTestId("flight-select-GW200").click();
            page.getByTestId("flight-continue-to-passengers").click();
            page.getByTestId("flight-passenger-name").fill(passengerName);
            page.getByTestId("flight-passenger-email").fill(passengerEmail);
            page.getByTestId("flight-passenger-phone").fill(passengerPhone);
            page.getByTestId("flight-continue-to-payment").click();
            page.getByTestId("flight-card-number").fill(cardNumber);
            page.getByTestId("flight-expiry").fill(cardExpiryDate);
            page.getByTestId("flight-cvv").fill(cardCVV);
            page.getByTestId("flight-book").click();

            assertThat(page.getByTestId("flight-booking-success"))
                    .hasText("Booking Confirmed!");
            assertThat(page.getByTestId("flight-booking-success"))
                    .isVisible();

            Locator confirmation = page.locator(
                    "p.text-muted:has([data-testid='flight-pnr'])"
            );

            assertThat(confirmation).containsText("Booking reference");
            assertThat(confirmation.locator("[data-testid='flight-pnr']"))
                    .hasText(Pattern.compile("[A-Z0-9]{8}"));
            assertThat(confirmation).containsText("· a confirmation was sent to " + passengerEmail + ".");

        }
    }

// TODO: Once this form is fixed, add automated tests covering multiple passengers.

}
