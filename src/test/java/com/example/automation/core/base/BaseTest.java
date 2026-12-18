package com.example.automation.core.base;

import com.example.automation.driver.DriverManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.TestInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Базовый класс UI-тестов с настройкой и завершением браузерной сессии. */
public abstract class BaseTest {

    private static final Logger log = LoggerFactory.getLogger(BaseTest.class);

    /** Глобальная конфигурация Selenide задаётся перед тестами каждого класса-наследника. */
    @BeforeAll
    protected static void configureBrowser() {
        DriverManager.configure();
    }

    @BeforeEach
    protected void logTestStart(TestInfo testInfo) {
        log.info("Начало выполнения теста: {}", testInfo.getDisplayName());
    }

    /** Закрывает браузерную сессию после каждого теста. */
    @AfterEach
    protected void closeBrowser(TestInfo testInfo) {
        DriverManager.closeBrowser();
        log.info("Завершение выполнения теста: {}", testInfo.getDisplayName());
    }
}
