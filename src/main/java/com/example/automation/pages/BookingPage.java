package com.example.automation.pages;

import com.codeborne.selenide.SelenideElement;
import com.example.automation.core.base.BasePage;
import com.example.automation.utils.ScreenshotUtils;
import io.qameta.allure.Step;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;
import static com.codeborne.selenide.Selenide.webdriver;
import static com.codeborne.selenide.WebDriverConditions.urlContaining;

/** Страница просмотра выбранного авиабилета. */
public class BookingPage extends BasePage {

    private static final Logger log = LoggerFactory.getLogger(BookingPage.class);

    private static final String BLOCK = "[data-id='short-order-info.block']";
    private static final String DIRECTION = "[data-id='short-order-info.block.flight-info.trip-direction']";
    private static final String TITLE = "short-order-info.block.flight-info.trip-direction.title.";
    private static final String PRICE = "[data-id='avia.booking.summary_total-price']";
    private static final String PASSENGER_CATEGORY = "[data-id='avia.booking.passenger-preview_category']";
    private static final Pattern CURRENCY = Pattern.compile("\\p{Sc}");

    @Step("Дождаться загрузки страницы бронирования")
    public BookingPage shouldBeLoaded() {
        webdriver().shouldHave(urlContaining("/avia/booking"));
        $(BLOCK).shouldBe(visible, Duration.ofSeconds(90));
        direction(0).shouldBe(visible);
        direction(1).shouldBe(visible);
        $(PRICE).shouldBe(visible);
        ScreenshotUtils.attachScreenshot("Страница бронирования");
        log.info("Страница бронирования успешно загружена");
        return this;
    }

    public String getDepartureCity() {
        return city(0, "departure");
    }

    public String getArrivalCity() {
        return city(0, "arrival");
    }

    public String getReturnDepartureCity() {
        return city(1, "departure");
    }

    public String getReturnArrivalCity() {
        return city(1, "arrival");
    }

    public String getDepartureDate() {
        return departureDate(0);
    }

    public String getReturnDate() {
        return departureDate(1);
    }

    public BigDecimal getPrice() {
        String value = $(PRICE).getText().replaceAll("[\\s\\u00A0\\u202F]", "");
        return new BigDecimal(value);
    }

    public String getCurrency() {
        // Символ валюты расположен рядом с числом в родительском элементе.
        String text = $(PRICE).$x("..").getText();
        Matcher currency = CURRENCY.matcher(text);
        if (!currency.find()) {
            throw new IllegalStateException("Не удалось прочитать валюту итоговой цены: " + text);
        }
        return currency.group();
    }

    public int getAdultsCount() {
        return getPassengerCategoryCount("взрослый");
    }

    public int getChildrenCount() {
        return getPassengerCategoryCount("ребёнок");
    }

    public int getInfantsCount() {
        return getPassengerCategoryCount("младенец");
    }

    private int getPassengerCategoryCount(String expectedCategory) {
        String normalizedExpected = normalizeCategory(expectedCategory);
        long count = $$(PASSENGER_CATEGORY).texts().stream()
                .map(BookingPage::normalizeCategory)
                .filter(normalizedExpected::equals)
                .count();
        return Math.toIntExact(count);
    }

    private static String normalizeCategory(String category) {
        return category.trim().toLowerCase(Locale.ROOT).replace('ё', 'е');
    }

    private SelenideElement direction(int index) {
        return $(BLOCK).$$(DIRECTION).get(index);
    }

    private String city(int index, String field) {
        return direction(index).$("[data-id='" + TITLE + field + "']")
                .getText().split(",", 2)[0].trim();
    }

    private String departureDate(int index) {
        // Берём дату отправления каждого направления, включая обратное.
        return direction(index).$("[data-id='top-header.flight_info.segment_departure_date']")
                .getText().split(",", 2)[0].trim().toLowerCase(Locale.ROOT);
    }
}
