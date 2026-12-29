package com.example.automation.components;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.Objects;

import static com.codeborne.selenide.Condition.attribute;
import static com.codeborne.selenide.Condition.enabled;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;

/** Основной тариф конкретной карточки перелёта. */
public class FlightCardComponent {

    private static final Logger log = LoggerFactory.getLogger(FlightCardComponent.class);

    private static final String ROUTE = "[data-id='top-header.flight_info.segment_route']";
    private static final String PRICE = "[data-id='avia.results.recommendation.price'], [data-id='avia_tariff_card.price']";
    private final SelenideElement root;

    public FlightCardComponent(SelenideElement root) {
        this.root = Objects.requireNonNull(root, "Корень карточки не должен быть null");
    }

    public String getDepartureCity() {
        return city(0, "segment_departure.place");
    }

    public String getArrivalCity() {
        return city(0, "segment_arrival.place");
    }

    public String getReturnDepartureCity() {
        return city(1, "segment_departure.place");
    }

    public String getReturnArrivalCity() {
        return city(1, "segment_arrival.place");
    }

    private String city(int direction, String field) {
        // После запятой сайт показывает аэропорт и его код. Для маршрута нужен город.
        return route(direction).$("[data-id='top-header.flight_info." + field + "']")
                .getText().split(",", 2)[0].trim();
    }

    public String getDepartureDate() {
        return departureDate(0);
    }

    public String getReturnDate() {
        return departureDate(1);
    }

    private String departureDate(int direction) {
        // Год в карточке не показан, поэтому сохраняем только отображаемую часть.
        return route(direction).$("[data-id='top-header.flight_info.segment_departure_date']")
                .getText().split(",", 2)[0].trim().toLowerCase(Locale.ROOT);
    }

    private SelenideElement route(int direction) {
        return root.$$(ROUTE).get(direction);
    }

    public BigDecimal getPrice() {
        String value = root.$(PRICE).getText().replaceAll("[\\s\\u00A0\\u202F]", "");
        return new BigDecimal(value);
    }

    public String getCurrency() {
        SelenideElement price = root.$(PRICE);
        // Символ валюты находится рядом с числом в родительском элементе.
        return price.$x("..").getText().replace(price.getText(), "").trim();
    }

    public boolean isCheapest() {
        SelenideElement recommendation = root.$x(
                "ancestor-or-self::*[@data-id='avia.results.recommendation'][1]");
        return recommendation.exists() && recommendation.getText().toLowerCase(Locale.ROOT)
                .replace('ё', 'е').contains("самый дешевый");
    }

    public FlightSnapshot snapshot() {
        return new FlightSnapshot(getDepartureCity(), getArrivalCity(),
                getReturnDepartureCity(), getReturnArrivalCity(), getDepartureDate(),
                getReturnDate(), getPrice(), getCurrency());
    }

    @Step("Выбрать авиабилет")
    public void select() {
        SelenideElement button = root.$("[data-id='avia_tariff_card.select-tariff-button']");
        if (button.exists()) {
            button.shouldBe(visible, enabled).click();
        } else {
            root.shouldHave(attribute("role", "button")).shouldBe(visible, enabled).click();
            $("[data-id='flight-info-modal.footer-ok-button']").shouldBe(visible, enabled).click();
        }
        log.info("Выбран авиабилет; выполняется переход к странице бронирования");
    }

    /** Снимок отображаемых данных без ссылок на элементы страницы. */
    public static final class FlightSnapshot {
        private final String departureCity;
        private final String arrivalCity;
        private final String returnDepartureCity;
        private final String returnArrivalCity;
        private final String departureDate;
        private final String returnDate;
        private final BigDecimal price;
        private final String currency;

        public FlightSnapshot(String departureCity, String arrivalCity, String returnDepartureCity,
                              String returnArrivalCity, String departureDate, String returnDate,
                              BigDecimal price, String currency) {
            this.departureCity = departureCity;
            this.arrivalCity = arrivalCity;
            this.returnDepartureCity = returnDepartureCity;
            this.returnArrivalCity = returnArrivalCity;
            this.departureDate = departureDate;
            this.returnDate = returnDate;
            this.price = price;
            this.currency = currency;
        }

        public String getDepartureCity() {
            return departureCity;
        }

        public String getArrivalCity() {
            return arrivalCity;
        }

        public String getReturnDepartureCity() {
            return returnDepartureCity;
        }

        public String getReturnArrivalCity() {
            return returnArrivalCity;
        }

        public String getDepartureDate() {
            return departureDate;
        }

        public String getReturnDate() {
            return returnDate;
        }

        public BigDecimal getPrice() {
            return price;
        }

        public String getCurrency() {
            return currency;
        }
    }
}
