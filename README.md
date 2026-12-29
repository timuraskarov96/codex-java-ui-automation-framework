# Codex Java UI Automation Framework

Фреймворк для автоматизации тестирования веб-интерфейса, разработанный с помощью OpenAI Codex в роли AI-агента.

---

## О проекте

Учебный проект для портфолио Java AQA специалиста. Содержит сквозной сценарий поиска авиабилетов на [Aviakassa](https://www.aviakassa.com/).

## Технологический стек

| Технология | Версия |
| --- | --- |
| Java | 24 |
| Gradle Wrapper | 9.9.4 |
| Selenide | 7.19.3 |
| Selenium | 4.54.0 (транзитивная зависимость) |
| JUnit Jupiter | 5.14.5 |
| Allure JUnit Adapter | 2.35.6 |
| AspectJ Weaver | 1.9.27 |
| Allure Report CLI | 2.46.2 |
| SLF4J | 2.0.20 |
| Logback | 1.6.8 |
| AI-агент | OpenAI Codex |

---

## Основные возможности

- Паттерны Page Object и Page Component.
- Цепочки вызовов методов страниц и компонентов.
- Централизованная настройка браузера и управление его жизненным циклом.
- Динамический расчёт дат вылета и возвращения.
- Шаги Allure с аннотацией `@Step` и AspectJ.
- Ручное прикрепление скриншотов к отчёту.
- Логирование через SLF4J и Logback.
- Gradle Wrapper и сквозной UI-тест.

---

## Структура проекта

```text
codex-java-ui-automation-framework/
├── .agents/skills/                 # Проектные скиллы Codex
├── .gitlab-ci.yml                  # Запуск FlightSearchTest и публикация Allure
├── ci/                             # Установка Chrome и сборка сайта отчёта
├── docs/development-guidelines.md  # Технические правила проекта
├── gradle/wrapper/                 # Файлы Gradle Wrapper
├── src/
│   ├── main/
│   │   ├── java/com/example/automation/
│   │   │   ├── components/
│   │   │   │   ├── FlightCardComponent.java
│   │   │   │   └── FlightSearchComponent.java
│   │   │   ├── config/ConfigReader.java
│   │   │   ├── core/base/BasePage.java
│   │   │   ├── driver/DriverManager.java
│   │   │   ├── pages/
│   │   │   │   ├── BookingPage.java
│   │   │   │   ├── HomePage.java
│   │   │   │   └── SearchResultsPage.java
│   │   │   └── utils/ScreenshotUtils.java
│   │   └── resources/
│   │       ├── config.properties
│   │       └── logback.xml
│   └── test/
│       ├── java/com/example/automation/
│       │   ├── core/base/BaseTest.java
│       │   └── tests/FlightSearchTest.java
│       └── resources/allure.properties
├── .gitignore
├── build.gradle
├── gradle.properties
├── gradlew
├── gradlew.bat
├── README.md
└── settings.gradle
```

---

## Сценарий тестирования

`FlightSearchTest` ищет билет туда и обратно по маршруту Москва — Казань. Даты рассчитываются динамически. В поиске заданы 2 взрослых, 1 ребёнок, 1 младенец и бизнес-класс. Тест проверяет форму и результаты поиска, выбирает рекомендацию с отметкой «Самый дешёвый», затем сверяет маршрут, даты, стоимость, валюту и категории пассажиров на странице бронирования.

Тест завершается на странице бронирования: персональные данные не вводятся, бронирование не подтверждается, оплата не выполняется. Тест выбирает предложение с отметкой «Самый дешёвый», но не вычисляет минимальную стоимость среди всех предложений. Класс обслуживания отдельно на странице бронирования не проверяется.

---

## Предварительные требования

- JDK 24.
- Google Chrome.
- Доступ к интернету.
- Allure Report CLI 2.46.2 — необязательно, нужен для создания и открытия HTML-отчёта.

Отдельно устанавливать Gradle не требуется: в проект включён Gradle Wrapper.

---

## Запуск тестов

### Windows PowerShell

```powershell
.\gradlew.bat clean test
.\gradlew.bat test --tests "*FlightSearchTest"
.\gradlew.bat clean build
```

### macOS / Linux

```bash
./gradlew clean test
./gradlew test --tests "*FlightSearchTest"
./gradlew clean build
```

При необходимости разрешите запуск Wrapper в macOS или Linux:

```bash
chmod +x gradlew
```

---

## GitLab CI/CD

GitHub остаётся основным репозиторием. Конфигурация [GitLab CI](.gitlab-ci.yml) рассчитана на Linux Runner с архитектурой amd64. Для ручного запуска выберите **Build → Pipelines → New pipeline** и ветку `main` в GitLab. Push в `main` на GitLab также запускает тест. Расписания, теги и другие ветки исключены.

1. Задание `flight-search` устанавливает [Chrome for Testing и ChromeDriver](ci/install-chrome.sh) одной версии и запускает `FlightSearchTest` на JDK 24 в режиме Headless. Локальные настройки браузера сохраняются.
2. Задание `publish-allure` [собирает отчёт](ci/publish-allure.sh) из результатов текущего запуска, включая упавший тест. Ошибка теста сохраняет красный статус пайплайна. Если результатов нет, предыдущая публикация остаётся на Pages.
3. Адрес отчёта доступен в **Deploy → Pages** после первой публикации. Сверьте номер пайплайна и коммит в Allure. Логи и исходные данные Allure сохраняются как артефакты на 7 дней с учётом политики хранения GitLab.

Для публичного проекта проверьте анонимный доступ к Pages и видимость пайплайнов. Не используйте реальные персональные данные в сценариях. Для защиты от публикации устаревшего отчёта включите в настройках CI/CD предотвращение устаревших развёртываний для окружения `allure-pages`.

---

## Конфигурация

Настройки по умолчанию находятся в `src/main/resources/config.properties`.

| Параметр | Значение по умолчанию | Описание |
| --- | --- | --- |
| `base.url` | `https://www.aviakassa.com/` | URL приложения |
| `browser` | `chrome` | Браузер |
| `headless` | `false` | Запуск без графического интерфейса |
| `timeout` | `10000` | Таймаут ожидания элементов, миллисекунды |
| `page.load.timeout` | `60000` | Таймаут загрузки страницы, миллисекунды |
| `browser.size` | `1554x882` | Размер окна браузера |

---

## Отчёты Allure

Allure JUnit Adapter сохраняет результаты тестов. Шаги размечены аннотацией `@Step` и обрабатываются AspectJ; скриншоты прикрепляются вручную.

Результаты сохраняются в `build/allure-results`. Для создания и открытия HTML-отчёта используйте Allure Report CLI:

```bash
allure generate build/allure-results -o build/allure-report --clean
allure open build/allure-report
```

Также можно запустить:

```bash
allure serve build/allure-results
```

Последний проверенный успешный запуск содержал 19 шагов и 6 PNG-вложений. Задача Gradle `clean` удаляет предыдущие результаты сборки, включая результаты тестов и отчёты Allure.

---

## Логирование

SLF4J и Logback записывают сообщения уровня INFO в консоль и файл `build/logs/framework.log`. Используется кодировка UTF-8.

---

## Разработка с OpenAI Codex

Фреймворк разработан с помощью OpenAI Codex под руководством пользователя и при поддержке ChatGPT. Пользователь определял архитектуру, требования и ограничения реализации, а также принимал результаты каждого этапа.

Процесс включал:

- Проектирование архитектуры и декомпозицию задач.
- Подготовку промптов и реализацию с помощью AI-агента.
- Code review и проверку сборки и тестов.
- Поэтапное согласование результатов.

### Как использовать проектные скиллы

Откройте корень клонированного репозитория в Codex. Каждый скилл содержит инструкцию в `.agents/skills/<имя>/SKILL.md` и ссылается на [технические правила проекта](docs/development-guidelines.md). Все инструкции доступны в репозитории. Для запуска тестов через Gradle установка Codex не требуется.

Введите в чате Codex имя скилла с префиксом `$` и опишите задачу. Например, `$code-review Проверь, что цена и маршрут считываются из одной карточки рейса`.

| Скилл | Пример задачи |
| --- | --- |
| [`$create-page-object`](.agents/skills/create-page-object/SKILL.md) | Добавить в BookingPage проверку готовности блока пассажиров |
| [`$create-ui-test`](.agents/skills/create-ui-test/SKILL.md) | Проверить сохранение параметров поиска для одного взрослого |
| [`$code-review`](.agents/skills/code-review/SKILL.md) | Найти проверки, которые могут пройти при неверном результате |
| [`$analyze-test-failure`](.agents/skills/analyze-test-failure/SKILL.md) | Сопоставить ошибку FlightSearchTest с логом и снимком Allure |
| [`$generate-allure-report`](.agents/skills/generate-allure-report/SKILL.md) | Собрать отчёт по результатам последнего запуска |
| [`$refactor-java`](.agents/skills/refactor-java/SKILL.md) | Вынести повторяющиеся действия с формой в FlightSearchComponent |
| [`$pre-commit-check`](.agents/skills/pre-commit-check/SKILL.md) | Проверить состав коммита и результаты тестов |
| [`$manage-project-skills`](.agents/skills/manage-project-skills/SKILL.md) | Создать скилл, обновить инструкции или сверить их с GitHub |

После правок Java проверьте разницу в коде, скомпилируйте проект и запустите затронутые тесты. Для изменений драйвера или базовых классов запустите весь набор. Сверьте выполненные проверки и вложения с ожидаемым сценарием.

Сценарии останавливаются до ввода личных данных, подтверждения бронирования и оплаты. Скилл `$pre-commit-check` запускается в Codex, не устанавливает Git-хуки и не публикует изменения.

### Как обновлять скиллы

После изменения архитектуры, зависимостей или стандартов разработки проверьте связанные инструкции. Укажите в запросе, нужна ли только проверка, локальная правка или публикация.

- **Аудит** — `$manage-project-skills Проверь, соответствует ли create-ui-test текущему BaseTest. Покажи расхождения без правок.`
- **Обновление** — `$manage-project-skills Обнови create-ui-test по правилам проекта и проверь ссылки в README.`
- **Публикация** — `$manage-project-skills Проверь изменения create-ui-test, создай коммит и отправь его в main на GitHub.`

Скилл сверяет инструкции с кодом и документацией. Правки остаются локальными до явного поручения опубликовать их.

