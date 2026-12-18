package com.example.automation.pages;

import io.qameta.allure.Step;
import com.example.automation.components.FlightSearchComponent;
import com.example.automation.core.base.BasePage;
import com.example.automation.driver.DriverManager;
import com.example.automation.utils.ScreenshotUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;

/** Главная страница Aviakassa. */
public class HomePage extends BasePage {

    private static final Logger log = LoggerFactory.getLogger(HomePage.class);

    private final FlightSearchComponent flightSearch = new FlightSearchComponent();

    @Step("Открыть главную страницу Aviakassa")
    public HomePage open() {
        DriverManager.openPage("/");
        log.info("Открыта главная страница Aviakassa");
        return this;
    }

    @Step("Проверить загрузку главной страницы")
    public HomePage shouldBeLoaded() {
        // Форма и её кнопка поиска должны быть видны на главной странице.
        $("[data-id='top-header.avia.search-form']").shouldBe(visible);
        $("[data-id='top-header.avia.search-form.segment.submit-button']").shouldBe(visible);
        ScreenshotUtils.attachScreenshot("Главная страница");
        log.info("Главная страница Aviakassa успешно загружена");
        return this;
    }

    public FlightSearchComponent flightSearch() {
        return flightSearch;
    }
}
