package scooter;

import client.CourierClient;
import io.qameta.allure.Description;
import io.qameta.allure.junit5.AllureJunit5;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.hamcrest.Matchers.*;

@ExtendWith(AllureJunit5.class)
public class OrderListTest {

    private CourierClient courierClient;

    @BeforeEach
    public void setUp() {
        courierClient = new CourierClient();
    }

    @Test
    @Description("Проверка получения списка заказов. Ожидаем код 200 и непустой список orders")
    public void shouldReturnOrdersList() {
        courierClient.getOrdersList()
                .then()
                .statusCode(200)
                .body("orders", notNullValue())
                .body("orders", hasSize(greaterThan(0)));
    }
}
