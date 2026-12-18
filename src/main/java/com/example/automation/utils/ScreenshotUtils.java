package com.example.automation.utils;

import com.example.automation.driver.DriverManager;
import io.qameta.allure.Allure;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.ByteArrayInputStream;
import java.io.IOException;

/** Вспомогательные методы для ручного добавления снимков экрана в Allure. */
public final class ScreenshotUtils {

    private static final Logger log = LoggerFactory.getLogger(ScreenshotUtils.class);

    private ScreenshotUtils() {
    }

    /** Получает PNG текущей страницы и связывает его с выполняемым шагом Allure. */
    public static void attachScreenshot(String name) {
        byte[] screenshot = ((TakesScreenshot) DriverManager.getWebDriver())
                .getScreenshotAs(OutputType.BYTES);

        try (ByteArrayInputStream image = new ByteArrayInputStream(screenshot)) {
            Allure.addAttachment(name, "image/png", image, ".png");
            log.info("Скриншот прикреплён к Allure: {}", name);
        } catch (IOException exception) {
            throw new IllegalStateException("Не удалось закрыть поток снимка экрана", exception);
        }
    }
}
