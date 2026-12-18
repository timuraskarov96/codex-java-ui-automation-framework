package com.example.automation.pages;

import com.codeborne.selenide.SelenideElement;
import com.example.automation.components.FlightCardComponent;
import com.example.automation.components.FlightSearchComponent;
import com.example.automation.core.base.BasePage;
import com.example.automation.utils.ScreenshotUtils;
import io.qameta.allure.Step;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.codeborne.selenide.Condition.match;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;
import static com.codeborne.selenide.Selenide.webdriver;
import static com.codeborne.selenide.WebDriverConditions.urlContaining;

/** Страница результатов поиска авиабилетов. */
public class SearchResultsPage extends BasePage {

    private static final Logger log = LoggerFactory.getLogger(SearchResultsPage.class);

    private static final Duration RESULTS_TIMEOUT = Duration.ofSeconds(90);
    private static final String PRICE = "[data-id='avia_tariff_card.price']";
    private static final String SELECT = "[data-id='avia_tariff_card.select-tariff-button']";
    private static final Pattern NUMBER = Pattern.compile("\\d+");
    private final FlightSearchComponent flightSearch = new FlightSearchComponent();

    @Step("Дождаться загрузки результатов поиска")
    public SearchResultsPage shouldBeLoaded() {
        // Поиск на сайте может занимать существенно больше обычного ожидания элемента.
        webdriver().shouldHave(urlContaining("/avia/search"));
        $$(PRICE).findBy(visible).shouldBe(visible, RESULTS_TIMEOUT);
        $$(SELECT).findBy(visible).shouldBe(visible, RESULTS_TIMEOUT);
        ScreenshotUtils.attachScreenshot("Результаты поиска");
        log.info("Результаты поиска успешно загружены");
        return this;
    }

    public int getResultsCount() {
        String text = $("[data-id='avia.sort_recommendations.shown_results']").getText();
        Matcher numbers = NUMBER.matcher(text);
        int count = -1;
        // Если сайт показывает «показано N из M», берём последнее число.
        while (numbers.find()) {
            count = Integer.parseInt(numbers.group());
        }
        if (count < 0) {
            throw new IllegalStateException("Не удалось прочитать количество результатов: " + text);
        }
        log.info("Фактическое количество результатов поиска: {}", count);
        return count;
    }

    @Step("Найти рекомендацию «Самый дешёвый»")
    public FlightCardComponent findCheapestCard() {
        SelenideElement recommendation = $$("[data-id='avia.results.recommendation']")
                .findBy(match("рекомендация «Самый дешёвый»", element -> element.getText()
                        .toLowerCase(Locale.ROOT).replace('ё', 'е').contains("самый дешевый")));
        recommendation.shouldBe(visible, RESULTS_TIMEOUT);
        recommendation.$(PRICE).shouldBe(visible);
        recommendation.$(SELECT).shouldBe(visible);
        log.info("Найдена рекомендация «Самый дешёвый»");
        return new FlightCardComponent(recommendation);
    }

    public FlightSearchComponent flightSearch() {
        return flightSearch;
    }
}
