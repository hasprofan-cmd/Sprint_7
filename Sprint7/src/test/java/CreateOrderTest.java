import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.Random;
import java.util.stream.Stream;

import static io.restassured.RestAssured.given;
import static org.hamcrest.core.IsNull.notNullValue;

public class CreateOrderTest {

    private String track;

    @BeforeEach
    public void setUp() {
        RestAssured.baseURI = "https://qa-scooter.education-services.ru";
    }

    private static Stream<Arguments> orderColor() {
        return Stream.of(
                Arguments.of("Без цвета", null),
                Arguments.of("Один цвет BLACK", List.of("BLACK")),
                Arguments.of("Один цвет GREY", List.of("GREY")),
                Arguments.of("Оба цвета", List.of("BLACK", "GREY"))
        );
    }

    @Step("Создание заказа")
    private Response createOrder(Order order) {
        return given()
                .header("Content-type", "application/json")
                .body(order)
                .post("/api/v1/orders");
    }

    private Order buildOrder(List<String> color) {
        String pref = String.valueOf(new Random().nextInt(99999));
        Order order = new Order(
                "Иван" + pref,
                "Иванов" + pref,
                "ул. Ленина",
                "1",
                "+7999" + pref,
                1,
                "2026-12-25",
                "комментарий"
        );
        order.setColor(color);
        return order;
    }

    @Step("Отмена заказа")
    private void cancelOrder(String track) {
        given()
                .header("Content-type", "application/json")
                .body("{\"track\": " + track + "}")
                .put("/api/v1/orders/cancel");
    }

    @ParameterizedTest
    @MethodSource("orderColor")
    @DisplayName("Успешное создание заказа: {0}")
    public void createOrderSuccess(String description, List<String> color) {
        Order order = buildOrder(color);

        Response response = createOrder(order);

        response.then()
                .statusCode(201)
                .body("track", notNullValue());

        track = response.then().extract().path("track").toString();
    }

    @AfterEach
    public void tearDown() {
        if (track != null) {
            cancelOrder(track);
        }
    }
}