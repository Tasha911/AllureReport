import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;
import com.codeborne.selenide.logevents.SelenideLogger;
import io.qameta.allure.Description;
import io.qameta.allure.Severity;
import io.qameta.allure.selenide.AllureSelenide;
import org.junit.jupiter.api.*;
import org.openqa.selenium.Keys;

import java.time.Duration;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selenide.*;
import static io.qameta.allure.SeverityLevel.CRITICAL;

public class CardDeliveryTest {

    @BeforeAll
    static void setUpAll() {
        SelenideLogger.addListener("allure", new AllureSelenide());
    }

    @AfterAll
    static void tearDownAll() {
        SelenideLogger.removeListener("allure");
    }

    @BeforeEach
    void setup() {
        open("http://localhost:9999");
    }

    @Test
    @DisplayName("Заказ доставки карты")
    @Description("Тестирование новой функции формы заказа доставки карты")
    @Severity(CRITICAL)
    void generatingDataForReRegistration() {
        // генерируем данные пользователя
        var user = DataGenerator.Registration.generateUser("ru");
        // генерируем дату через 4 дня от текущей
        var meetingDate = DataGenerator.generateDate(4);

        // находим form и проверяем на видимость
        SelenideElement form = $$("form").find(Condition.visible);

        // в form нахдом поле city, очищаем его, заполняем сгенерированными данными
        form.$("[data-test-id='city'] input").press(Keys.SHIFT, Keys.HOME).press(Keys.BACK_SPACE).setValue(user.getCity());

        // в form нахдом поле date, очищаем его, заполняем сгенерированной датой
        form.$("[data-test-id='date'] input").press(Keys.SHIFT, Keys.HOME).press(Keys.BACK_SPACE).setValue(meetingDate);

        // в form заполняем поде ФИО сгенерированными данными
        form.$("[data-test-id='name'] input").setValue(user.getName());

        // в form заполняем поде Мобильный телефон сгенерированными данными
        form.$("[data-test-id='phone'] input").setValue(user.getPhone());

        // в form кликаем на checkbox agreement (setSelected(true);)
        form.$("[data-test-id='agreement']").click();

        // в form кликаем на кнопку с надписью "Запланировать"
        SelenideElement submitButton = form.$(".button").shouldHave(text("Запланировать"));
        submitButton.click();
        submitButton.click();

        // находим уведомление, оно видимо, время загрузки до 15 сек., имеет надпись "Необхлдимо подтверждение..."
        $("[data-test-id='replan-notification']")
                .shouldBe(Condition.visible, Duration.ofSeconds(15))
                .shouldHave(text("Необходимо подтверждение У вас уже запланирована встреча на другую дату. Перепланировать?"));

        // в классе .button__text находим кнопку, она видима и содержит текст "Перепланировать", кликаем на кнопку
        $("[data-test-id='replan-notification'] .button__text")
                .shouldBe(Condition.visible)
                .shouldHave(text("Перепланировать"))
                .click();

        // находим уведомление, оно видимо, время загрузки до 15 сек., имеет надпись "Успешно Встреча... + meetingDate"
        $("[data-test-id='success-notification']")
                .shouldBe(Condition.visible, Duration.ofSeconds(15))
                .shouldHave(text("Успешно! Встреча успешно запланирована на " + meetingDate));
    }

}
