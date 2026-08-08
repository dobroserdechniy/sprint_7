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

@ExtendWith(AllureJunit5.class)
public class CourierCreateTest {

    private CourierClient courierClient;
    private int courierId;

    @BeforeEach
    public void setUp() {
        courierClient = new CourierClient();
        courierId = 0;
    }

    @AfterEach
    public void tearDown() {
        if (courierId != 0) {
            courierClient.delete(courierId);
        }
    }

    @Test
    @Description("Успешное создание курьера. Код 201, тело ok: true")
    public void courierCanBeCreatedWithValidData() {
        String login = "ninja_" + System.currentTimeMillis();
        Courier courier = new Courier(login, "1234", "saske");

        courierClient.create(courier)
                .then()
                .statusCode(201)
                .body("ok", equalTo(true));

        Response loginResponse = courierClient.login(new CourierCredits(login, "1234"));
        if (loginResponse.getStatusCode() == 200) {
            courierId = loginResponse.then().extract().path("id");
        }
    }

    @Test
    @Description("Нельзя создать двух одинаковых курьеров. Ошибка 409")
    public void cannotCreateTwoIdenticalCouriers() {
        String login = "duplicate_" + System.currentTimeMillis();
        Courier courier = new Courier(login, "1234", "saske");

        courierClient.create(courier).then().statusCode(201);

        courierClient.create(courier)
                .then()
                .statusCode(409)
                .body("message", equalTo("Этот логин уже используется. Попробуйте другой."));

        Response loginResponse = courierClient.login(new CourierCredits(login, "1234"));
        if (loginResponse.getStatusCode() == 200) {
            courierId = loginResponse.then().extract().path("id");
        }
    }

    @Test
    @Description("Создание курьера без логина. Ошибка 400")
    public void cannotCreateCourierWithoutLogin() {
        Courier courierWithoutLogin = new Courier(null, "1234", "saske");

        courierClient.create(courierWithoutLogin)
                .then()
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для создания учетной записи"));
    }

    @Test
    @Description("Создание курьера без пароля. Ошибка 400")
    public void cannotCreateCourierWithoutPassword() {
        String login = "ninja_" + System.currentTimeMillis();
        Courier courierWithoutPassword = new Courier(login, null, "saske");

        courierClient.create(courierWithoutPassword)
                .then()
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для создания учетной записи"));
    }
}
