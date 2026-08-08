package scooter;

import client.CourierClient;
import io.qameta.allure.Description;
import io.qameta.allure.junit5.AllureJunit5;
import model.Order;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;

import static org.hamcrest.Matchers.notNullValue;

@ExtendWith(AllureJunit5.class)
public class OrderCreateTest {

    private CourierClient courierClient;

    @BeforeEach
    public void setUp() {
        courierClient = new CourierClient();
    }

    private static Object[][] colorData() {
        return new Object[][] {
                { List.of("BLACK") },
                { List.of("GREY") },
                { List.of("BLACK", "GREY") },
                { List.of() }
        };
    }

    @ParameterizedTest
    @MethodSource("colorData")
    @Description("Параметризованный тест создания заказа с цветами")
    public void orderCanBeCreatedWithVariousColors(List<String> colors) {
        Order order = new Order(
                "Naruto",
                "Uchiha",
                "Konoha, 142 apt.",
                4,
                "+7 800 355 35 35",
                5,
                "2020-06-06",
                "Saske, come back to Konoha",
                colors
        );

        courierClient.createOrder(order)
                .then()
                .statusCode(201)
                .body("track", notNullValue());
    }
}
