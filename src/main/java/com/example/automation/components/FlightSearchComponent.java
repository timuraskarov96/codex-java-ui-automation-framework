package com.example.automation.components;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import org.openqa.selenium.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.util.Locale;
import java.util.Objects;

import static com.codeborne.selenide.CollectionCondition.size;
import static com.codeborne.selenide.CollectionCondition.sizeGreaterThan;
import static com.codeborne.selenide.Condition.enabled;
import static com.codeborne.selenide.Condition.exactValue;
import static com.codeborne.selenide.Condition.match;
import static com.codeborne.selenide.Condition.selected;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;

/** Форма поиска авиабилетов на Aviakassa. */
public class FlightSearchComponent {

    private static final Logger log = LoggerFactory.getLogger(FlightSearchComponent.class);

    private static final String PREFIX = "top-header.avia.search-form.segment.";
    private static final String POPOVER = "[data-id='popover'] ";
    private static final String DAYS = POPOVER + "table[role='grid'] td[data-day]:not([data-outside='true'])";
    private static final int MAX_MONTH_STEPS = 24;

    private final SelenideElement departure = field("departure-input-native_input");
    private final SelenideElement arrival = field("arrival-input-native_input");
    private final SelenideElement departureDate = visibleField("calendar-from-native_input");
    private final SelenideElement returnDate = visibleField("calendar-to-native_input");
    private final SelenideElement passengersButton = field("passengers-button");
    private final SelenideElement passengersForm = field("passengers-form");
    private final SelenideElement searchButton = field("submit-button");

    @Step("Выбрать город отправления: {city} ({code})")
    public FlightSearchComponent selectDeparture(String city, String code) {
        selectCity(departure, "departure-search-input-native_input", city, code);
        log.info("Выбран город отправления: {} ({})", city, code);
        return this;
    }

    @Step("Выбрать город прибытия: {city} ({code})")
    public FlightSearchComponent selectArrival(String city, String code) {
        selectCity(arrival, "arrival-search-input-native_input", city, code);
        log.info("Выбран город прибытия: {} ({})", city, code);
        return this;
    }

    private void selectCity(SelenideElement field, String mobileInput, String city, String code) {
        if (city == null || city.isBlank() || code == null || !code.matches("[A-Za-z]{3}")) {
            throw new IllegalArgumentException("Укажите название города и трёхбуквенный код города или аэропорта.");
        }
        String normalizedCode = code.toUpperCase(Locale.ROOT);
        field.click();
        // На широком экране редактируется само поле, на компактном открывается отдельное поле поиска.
        SelenideElement input = field.getAttribute("readonly") == null ? field : field(mobileInput);
        input.shouldBe(visible).sendKeys(Keys.chord(Keys.CONTROL, "a"), city.trim());

        String normalizedCity = city.trim();
        // В DOM строка содержит название с описанием и отдельную строку с кодом.
        ElementsCollection rows = $$(POPOVER + "div[data-id='']").filterBy(visible).filterBy(
                match("город " + normalizedCity + " и код " + normalizedCode, element -> {
                    var lines = element.getText().lines().map(String::trim).filter(line -> !line.isEmpty()).toList();
                    if (lines.size() < 2) {
                        return false;
                    }
                    String label = lines.getFirst();
                    String name = label.split(",", 2)[0].trim();
                    boolean cityMatches = name.equalsIgnoreCase(normalizedCity)
                            || name.toLowerCase(Locale.ROOT).startsWith(normalizedCity.toLowerCase(Locale.ROOT) + " (");
                    return cityMatches && lines.stream().anyMatch(normalizedCode::equals);
                }));
        rows.shouldHave(size(1));
        rows.first().click();
    }

    @Step("Выбрать дату вылета: {date}")
    public FlightSearchComponent selectDepartureDate(LocalDate date) {
        Objects.requireNonNull(date, "Дата вылета не должна быть null");
        departureDate.click();
        selectDate(date);
        log.info("Выбрана дата вылета: {}", date);
        return this;
    }

    @Step("Выбрать дату возвращения: {date}")
    public FlightSearchComponent selectReturnDate(LocalDate date) {
        Objects.requireNonNull(date, "Дата возвращения не должна быть null");
        // После выбора вылета календарь остаётся открытым для выбора обратной даты.
        if (!$(POPOVER + "table[role='grid']").is(visible)) {
            returnDate.click();
        }
        selectDate(date);
        log.info("Выбрана дата возвращения: {}", date);
        return this;
    }

    private void selectDate(LocalDate date) {
        for (int step = 0; step <= MAX_MONTH_STEPS; step++) {
            // Дожидаемся сетки и дней перед чтением границ текущих месяцев.
            $$(POPOVER + "table[role='grid']").findBy(visible).shouldBe(visible);
            ElementsCollection days = $$(DAYS).filterBy(visible);
            days.shouldHave(sizeGreaterThan(0));
            LocalDate first = LocalDate.parse(days.first().getAttribute("data-day"));
            LocalDate last = LocalDate.parse(days.last().getAttribute("data-day"));
            if (!date.isBefore(first) && !date.isAfter(last)) {
                ElementsCollection matching = $$(DAYS + "[data-day='" + date + "'] button").filterBy(visible);
                matching.shouldHave(size(1));
                matching.first().shouldBe(enabled).click();
                return;
            }
            if (step == MAX_MONTH_STEPS) {
                break;
            }
            String direction = date.isBefore(first) ? "Previous" : "Next";
            SelenideElement navigation = $(POPOVER + "button[aria-label='Go to the " + direction + " Month']");
            navigation.shouldBe(visible, enabled).click();
            days.first().shouldNotHave(com.codeborne.selenide.Condition.attribute("data-day", first.toString()));
        }
        throw new IllegalStateException("Дата " + date + " не найдена за " + MAX_MONTH_STEPS + " переходов по месяцам.");
    }

    @Step("Установить пассажиров: взрослых — {adults}, детей — {children}, младенцев — {infants}")
    public FlightSearchComponent setPassengers(int adults, int children, int infants) {
        if (adults < 1 || adults > 9 || children < 0 || children > 9 || infants < 0 || infants > adults) {
            throw new IllegalArgumentException(
                    "Укажите 1–9 взрослых, 0–9 детей и число младенцев не больше числа взрослых.");
        }
        openPassengers();
        // Сначала уменьшаем счётчики, чтобы освободить места для остальных категорий.
        adjustCounter("infant", infants, false);
        adjustCounter("child", children, false);
        adjustCounter("adults", adults, false);
        adjustCounter("adults", adults, true);
        adjustCounter("child", children, true);
        adjustCounter("infant", infants, true);
        verifyCounter("adults", adults);
        verifyCounter("child", children);
        verifyCounter("infant", infants);
        passengersButton.click();
        log.info("Выбрано количество пассажиров: взрослых={}, детей={}, младенцев={}",
                adults, children, infants);
        return this;
    }

    private void adjustCounter(String kind, int target, boolean increase) {
        String counter = "passengers-form.passengers_counter." + kind;
        SelenideElement input = counterInput(kind);
        int current = Integer.parseInt(input.getValue());
        for (int step = 0; step < 9 && (increase ? current < target : current > target); step++) {
            int next = current + (increase ? 1 : -1);
            SelenideElement button = field(counter + (increase ? "_add" : "_subtract"));
            try {
                button.shouldBe(enabled).click();
                input.shouldHave(exactValue(String.valueOf(next)));
            } catch (AssertionError exception) {
                throw new IllegalStateException("Не удалось изменить счётчик " + kind + " с " + current
                        + " до " + next + ". Возможно, достигнут лимит Aviakassa.", exception);
            }
            current = next;
        }
    }

    private void verifyCounter(String kind, int expected) {
        SelenideElement input = counterInput(kind);
        try {
            input.shouldHave(exactValue(String.valueOf(expected)));
        } catch (AssertionError exception) {
            throw new IllegalStateException("Счётчик " + kind + ": ожидалось " + expected
                    + ", фактически " + input.getValue() + ".", exception);
        }
    }

    private static SelenideElement counterInput(String kind) {
        return field("passengers-form.passengers_counter." + kind + "_input-native_input");
    }

    @Step("Выбрать класс обслуживания: {travelClass}")
    public FlightSearchComponent selectTravelClass(TravelClass travelClass) {
        Objects.requireNonNull(travelClass, "Класс обслуживания не должен быть null");
        openPassengers();
        field("passengers-form." + travelClass.locator).click();
        field("passengers-form." + travelClass.locator + "-native_input").shouldBe(selected);
        passengersButton.click();
        log.info("Выбран класс обслуживания: {}", travelClass);
        return this;
    }

    private void openPassengers() {
        if (!passengersForm.is(visible)) {
            passengersButton.click();
        }
        passengersForm.shouldBe(visible);
    }

    @Step("Выполнить поиск авиабилетов")
    public void search() {
        searchButton.shouldBe(visible, enabled).click();
        log.info("Запущен поиск авиабилетов");
    }

    /** Значение поля города, например «Самара, KUF». */
    public String getDepartureValue() {
        return departure.getValue();
    }

    /** Значение поля города, например «Москва, MOW». */
    public String getArrivalValue() {
        return arrival.getValue();
    }

    /** Отображаемая дата, например «25 декабря», без года. */
    public String getDepartureDateValue() {
        return departureDate.getValue();
    }

    /** Отображаемая дата, например «01 января», без года. */
    public String getReturnDateValue() {
        return returnDate.getValue();
    }

    /** Видимый текст кнопки с общим числом пассажиров и классом. */
    public String getPassengersValue() {
        return passengersButton.getText();
    }

    private static SelenideElement field(String suffix) {
        return $("[data-id='" + PREFIX + suffix + "']");
    }

    private static SelenideElement visibleField(String suffix) {
        // У календаря есть скрытый дубликат поля.
        return $$("[data-id='" + PREFIX + suffix + "']").findBy(visible);
    }

    public enum TravelClass {
        ECONOMY("service-economy_radio"),
        PREMIUM_ECONOMY("service-premiumEconomy_radio"),
        BUSINESS("service-business_radio"),
        FIRST("service-first_radio");

        private final String locator;

        TravelClass(String locator) {
            this.locator = locator;
        }
    }
}
