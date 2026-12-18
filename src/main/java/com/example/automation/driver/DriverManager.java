package com.example.automation.driver;

import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.WebDriverRunner;
import com.example.automation.config.ConfigReader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.openqa.selenium.WebDriver;

/** Настраивает Selenide и предоставляет доступ к текущей браузерной сессии. */
public final class DriverManager {

    private static final Logger log = LoggerFactory.getLogger(DriverManager.class);

    private DriverManager() {
    }

    /**
     * Применяет настройки до запуска браузера.
     * Глобальную конфигурацию следует задать до начала тестов и не менять при параллельном запуске.
     */
    public static void configure() {
        // Сначала считываем все значения: ошибка в настройках не оставит Selenide частично настроенным.
        String browser = ConfigReader.getBrowser();
        String baseUrl = ConfigReader.getBaseUrl();
        boolean headless = ConfigReader.isHeadless();
        long timeout = ConfigReader.getTimeoutMillis();
        long pageLoadTimeout = ConfigReader.getPageLoadTimeoutMillis();
        ConfigReader.BrowserSize size = ConfigReader.getBrowserSize();
        String browserSize = size.width() + "x" + size.height();

        log.info("Применение конфигурации браузера");

        Configuration.browser = browser;
        Configuration.baseUrl = baseUrl;
        Configuration.headless = headless;
        Configuration.timeout = timeout;
        Configuration.pageLoadTimeout = pageLoadTimeout;
        Configuration.browserSize = browserSize;
        log.info("Настройки браузера: browser={}, baseUrl={}, headless={}, timeout={} мс, "
                        + "pageLoadTimeout={} мс, browserSize={}",
                browser, baseUrl, headless, timeout, pageLoadTimeout, browserSize);
    }

    /** Открывает относительный путь от baseUrl или переданный абсолютный URL. */
    public static void openPage(String pathOrUrl) {
        Selenide.open(pathOrUrl);
    }

    /** Возвращает Selenium WebDriver текущего потока, если Selenide уже запустил браузер. */
    public static WebDriver getWebDriver() {
        if (!WebDriverRunner.hasWebDriverStarted()) {
            throw new IllegalStateException("WebDriver не запущен. Сначала откройте страницу через openPage().");
        }

        return WebDriverRunner.getWebDriver();
    }

    /** Закрывает браузер текущего потока; вызов безопасен и до его запуска. */
    public static void closeBrowser() {
        Selenide.closeWebDriver();
        log.info("Браузерная сессия закрыта");
    }
}
