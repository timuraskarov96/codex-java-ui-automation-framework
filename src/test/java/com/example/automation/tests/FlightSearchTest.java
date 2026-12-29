package com.example.automation.tests;

import com.example.automation.components.FlightCardComponent;
import com.example.automation.components.FlightCardComponent.FlightSnapshot;
import com.example.automation.components.FlightSearchComponent;
import com.example.automation.components.FlightSearchComponent.TravelClass;
import com.example.automation.core.base.BaseTest;
import com.example.automation.pages.BookingPage;
import com.example.automation.pages.HomePage;
import com.example.automation.pages.SearchResultsPage;
import com.example.automation.utils.ScreenshotUtils;
import io.qameta.allure.Step;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FlightSearchTest extends BaseTest {

    private static final Logger log = LoggerFactory.getLogger(FlightSearchTest.class);

    @Test
    @DisplayName("Поиск и выбор самого дешёвого билета Москва — Казань")
    void shouldSearchAndSelectCheapestFlight() {
        LocalDate departureDate = LocalDate.now().plusDays(3);
        LocalDate returnDate = departureDate.plusDays(5);
        log.info("Параметры сценария: Москва — Казань, вылет={}, возвращение={}, взрослых=2, детей=1, младенцев=1, класс=Бизнес",
                departureDate, returnDate);

        HomePage homePage = new HomePage().open().shouldBeLoaded();
        FlightSearchComponent homeSearch = homePage.flightSearch()
                .selectDeparture("Москва", "MOW")
                .selectArrival("Казань", "KZN")
                .selectDepartureDate(departureDate)
                .selectReturnDate(returnDate)
                .setPassengers(2, 1, 1)
                .selectTravelClass(TravelClass.BUSINESS);

        // setPassengers проверяет фактические значения взрослых, детей и младенцев.
        // selectTravelClass проверяет состояние выбранного radio input.
        assertSearchForm(homeSearch, departureDate, returnDate, "главной странице");
        homeSearch.search();

        SearchResultsPage resultsPage = new SearchResultsPage().shouldBeLoaded();
        assertResultsFound(resultsPage);
        assertSearchForm(resultsPage.flightSearch(), departureDate, returnDate,
                "странице результатов");

        FlightCardComponent cheapestCard = resultsPage.findCheapestCard();
        assertCheapestCard(cheapestCard, departureDate, returnDate);

        FlightSnapshot selectedFlight = cheapestCard.snapshot();
        log.info("Фактическая стоимость выбранного авиабилета: {} {}",
                selectedFlight.getPrice(), selectedFlight.getCurrency());
        cheapestCard.select();

        BookingPage bookingPage = new BookingPage().shouldBeLoaded();
        assertBookingPassengers(bookingPage);
        assertBookingMatches(selectedFlight, bookingPage);
        log.info("Все проверки тестового сценария успешно завершены");
    }

    @Step("Проверить наличие результатов поиска")
    private static void assertResultsFound(SearchResultsPage resultsPage) {
        assertTrue(resultsPage.getResultsCount() > 0,
                "Ожидался хотя бы один результат поиска авиабилетов");
    }

    @Step("Проверить рекомендацию «Самый дешёвый» для дат {departureDate} — {returnDate}")
    private static void assertCheapestCard(FlightCardComponent cheapestCard,
                                           LocalDate departureDate, LocalDate returnDate) {
        assertTrue(cheapestCard.isCheapest(),
                "У выбранной рекомендации должен отображаться значок «Самый дешёвый»");
        assertAll("Маршрут и цена рекомендации",
                () -> assertEquals("Москва", cheapestCard.getDepartureCity(),
                        "Город отправления рекомендации"),
                () -> assertEquals("Казань", cheapestCard.getArrivalCity(),
                        "Город прибытия рекомендации"),
                () -> assertEquals("Казань", cheapestCard.getReturnDepartureCity(),
                        "Город отправления обратного рейса"),
                () -> assertEquals("Москва", cheapestCard.getReturnArrivalCity(),
                        "Город прибытия обратного рейса"),
                () -> assertEquals(formatCardDate(departureDate), normalize(cheapestCard.getDepartureDate()),
                        "Дата вылета рекомендации"),
                () -> assertEquals(formatCardDate(returnDate), normalize(cheapestCard.getReturnDate()),
                        "Дата обратного вылета рекомендации"),
                () -> assertTrue(cheapestCard.getPrice().compareTo(BigDecimal.ZERO) > 0,
                        "Стоимость авиабилета должна быть больше нуля"),
                () -> assertEquals("₽", cheapestCard.getCurrency(),
                        "Ожидалась стоимость в рублях")
        );
        ScreenshotUtils.attachScreenshot("Самый дешёвый авиабилет");
    }

    @Step("Проверить количество и категории пассажиров на странице бронирования")
    private static void assertBookingPassengers(BookingPage bookingPage) {
        int adults = bookingPage.getAdultsCount();
        int children = bookingPage.getChildrenCount();
        int infants = bookingPage.getInfantsCount();
        log.info("Фактические категории пассажиров на странице бронирования: "
                        + "взрослых={}, детей={}, младенцев={}",
                adults, children, infants);
        assertAll("Количество и категории пассажиров на странице бронирования",
                () -> assertEquals(2, adults,
                        "На странице бронирования должны отображаться 2 взрослых"),
                () -> assertEquals(1, children,
                        "На странице бронирования должен отображаться 1 ребёнок"),
                () -> assertEquals(1, infants,
                        "На странице бронирования должен отображаться 1 младенец")
        );
    }

    @Step("Сравнить страницу бронирования с выбранным авиабилетом")
    private static void assertBookingMatches(FlightSnapshot selectedFlight, BookingPage bookingPage) {
        BigDecimal bookingPrice = bookingPage.getPrice();
        String bookingCurrency = bookingPage.getCurrency();
        log.info("Фактическая стоимость на странице бронирования: {} {}",
                bookingPrice, bookingCurrency);
        assertAll("Сравнение страницы бронирования с выбранным предложением",
                () -> assertEquals(selectedFlight.getDepartureCity(), bookingPage.getDepartureCity(),
                        "Город отправления на странице бронирования"),
                () -> assertEquals(selectedFlight.getArrivalCity(), bookingPage.getArrivalCity(),
                        "Город прибытия на странице бронирования"),
                () -> assertEquals(selectedFlight.getReturnDepartureCity(),
                        bookingPage.getReturnDepartureCity(),
                        "Город отправления обратного рейса на странице бронирования"),
                () -> assertEquals(selectedFlight.getReturnArrivalCity(),
                        bookingPage.getReturnArrivalCity(),
                        "Город прибытия обратного рейса на странице бронирования"),
                () -> assertEquals(selectedFlight.getDepartureDate(), bookingPage.getDepartureDate(),
                        "Дата вылета на странице бронирования"),
                () -> assertEquals(selectedFlight.getReturnDate(), bookingPage.getReturnDate(),
                        "Дата возвращения на странице бронирования"),
                () -> assertEquals(0, selectedFlight.getPrice().compareTo(bookingPrice),
                        "Стоимость на странице бронирования должна совпадать с выбранной карточкой"),
                () -> assertEquals(selectedFlight.getCurrency(), bookingCurrency,
                        "Валюта на странице бронирования должна совпадать с выбранной карточкой")
        );
        ScreenshotUtils.attachScreenshot("Результат проверки бронирования");
    }

    @Step("Проверить форму поиска на {pageDescription}")
    private static void assertSearchForm(FlightSearchComponent search, LocalDate departureDate,
                                         LocalDate returnDate, String pageDescription) {
        String passengers = normalize(search.getPassengersValue());
        String passengerCountValue = passengers.split(",", 2)[0].trim();
        int actualPassengerCount = passengerCountValue.matches("\\d+")
                ? Integer.parseInt(passengerCountValue) : -1;
        assertAll("Параметры поиска на " + pageDescription,
                () -> assertLocationValue(search.getDepartureValue(), "Москва", "MOW",
                        "Город отправления на " + pageDescription),
                () -> assertLocationValue(search.getArrivalValue(), "Казань", "KZN",
                        "Город прибытия на " + pageDescription),
                () -> assertEquals(formatFormDate(departureDate), normalize(search.getDepartureDateValue()),
                        "Дата вылета на " + pageDescription),
                () -> assertEquals(formatFormDate(returnDate), normalize(search.getReturnDateValue()),
                        "Дата возвращения на " + pageDescription),
                () -> assertEquals(4, actualPassengerCount,
                        "На " + pageDescription + " должно отображаться ровно 4 пассажира, "
                                + "фактическая сводка: " + passengers),
                () -> assertTrue(passengers.contains("бизнес"),
                        "На " + pageDescription + " должен отображаться бизнес-класс, фактически: "
                                + passengers)
        );
        // Метод проверяется и на результатах; снимок формы нужен только на главной странице.
        if ("главной странице".equals(pageDescription)) {
            ScreenshotUtils.attachScreenshot("Заполненная форма поиска");
        }
    }

    private static String formatFormDate(LocalDate date) {
        return date.format(DateTimeFormatter.ofPattern("dd MMMM", Locale.forLanguageTag("ru")));
    }

    private static String formatCardDate(LocalDate date) {
        return normalize(date.format(DateTimeFormatter.ofPattern("d MMM", Locale.forLanguageTag("ru"))));
    }

    private static String normalize(String value) {
        return value.trim().toLowerCase(Locale.forLanguageTag("ru")).replace('ё', 'е').replace(".", "");
    }

    private static void assertLocationValue(String actual, String city, String code, String message) {
        String normalized = normalize(actual);
        assertTrue(normalized.equals(normalize(city))
                        || normalized.equals(normalize(city + ", " + code)),
                message + ": ожидался город " + city + " (код " + code + "), фактически: " + actual);
    }
}
