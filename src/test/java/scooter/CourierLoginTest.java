package scooter;

import client.CourierClient;
import io.qameta.allure.Description;
import io.qameta.allure.junit5.AllureJunit5;
import io.restassured.response.Response;
import model.Courier;
import model.CourierCredits;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

@ExtendWith(AllureJunit5.class)
public class CourierLoginTest {

    private CourierClient courierClient;
    private String validLogin;
    private final String validPassword = "password123";
    private int courierId;

    @BeforeEach
    public void setUp() {
        courierClient = new CourierClient();
        courierId = 0;

        validLogin = "login_" + System.currentTimeMillis();
        Courier courier = new Courier(validLogin, validPassword, "Saske");
        courierClient.create(courier).then().statusCode(201);

        Response loginResponse = courierClient.login(new CourierCredits(validLogin, validPassword));
        if (loginResponse.getStatusCode() == 200) {
            courierId = loginResponse.then().extract().path("id");
        }
    }

    @AfterEach
    public void tearDown() {
        if (courierId != 0) {
            courierClient.delete(courierId);
        }
    }

    @Test
    @Description("Курьер может авторизоваться. Успешный запрос возвращает код 200 и id")
    public void courierCanLoginWithValidCredentials() {
        CourierCredits credits = new CourierCredits(validLogin, validPassword);

        courierClient.login(credits)
                .then()
                .statusCode(200)
                .body("id", notNullValue());
    }

    @Test
    @Description("Для авторизации нужно передать все обязательные поля. Запрос без логина возвращает ошибку 400")
    public void cannotLoginWithoutLoginField() {
        CourierCredits creditsWithoutLogin = new CourierCredits(null, validPassword);

        courierClient.login(creditsWithoutLogin)
                .then()
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для входа"));
    }

    @Test
    @Description("Для авторизации нужно передать все обязательные поля. Запрос без пароля возвращает ошибку 504")
    public void cannotLoginWithoutPasswordField() {
        CourierCredits creditsWithoutPassword = new CourierCredits(validLogin, null);

        courierClient.login(creditsWithoutPassword)
                .then()
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для входа"));
        //Данный сценарий падает, т.к скорее всего сервер не может обработать. Обсудили с наставником, решили оставить 400 код и чуть красный отчет
    }

    @Test
    @Description("Система вернет ошибку, если неправильно указать пароль. Код 404")
    public void cannotLoginWithIncorrectPassword() {
        CourierCredits incorrectPasswordCredits = new CourierCredits(validLogin, "wrong_password");

        courierClient.login(incorrectPasswordCredits)
                .then()
                .statusCode(404)
                .body("message", equalTo("Учетная запись не найдена"));
    }

    @Test
    @Description("Система вернет ошибку, если неправильно указать логин. Код 404")
    public void cannotLoginWithIncorrectLogin() {
        CourierCredits incorrectLoginCredits = new CourierCredits("wrong_login_" + System.currentTimeMillis(), validPassword);

        courierClient.login(incorrectLoginCredits)
                .then()
                .statusCode(404)
                .body("message", equalTo("Учетная запись не найдена"));
    }

    @Test
    @Description("Если авторизоваться под несуществующим пользователем, запрос возвращает ошибку 404")
    public void cannotLoginAsNonExistentUser() {
        CourierCredits nonExistentCredits = new CourierCredits("ghost_" + System.currentTimeMillis(), "ghostPass");

        courierClient.login(nonExistentCredits)
                .then()
                .statusCode(404)
                .body("message", equalTo("Учетная запись не найдена"));
    }
}
