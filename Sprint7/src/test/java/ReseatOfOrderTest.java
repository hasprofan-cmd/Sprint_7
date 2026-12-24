import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static io.restassured.RestAssured.given;
import static org.hamcrest.core.IsNull.notNullValue;

public class ReseatOfOrderTest {

    private String track;

    @BeforeEach
    public void setUp() {
        RestAssured.baseURI = "https://qa-scooter.education-services.ru";
    }

    @Step("Создание заказа и получение трека")
    private String createOrderAndGetTrack() {
        int pref = new Random().nextInt(9999);
        Order order = new Order(
                "Иван" + pref,
                "Иванов" + pref,
                "ул. Ленина, " + pref,
                "1",
                "+7999" + pref,
                1,
                "2026-12-25",
                "комментарий " + pref
        );

        return given()
                .header("Content-type", "application/json")
                .body(order)
                .post("/api/v1/orders")
                .then()
                .statusCode(201)
                .extract().path("track").toString();
    }

    @Step("Отмена заказа")
    private void cancelOrder(String track) {
        given()
                .header("Content-type", "application/json")
                .body("{\"track\": " + track + "}")
                .put("/api/v1/orders/cancel");
    }

    @Test
    @DisplayName("Успешное получение заказа по его номеру")
    public void reseatOfOrderByTrackSuccess() {
        track = createOrderAndGetTrack();

        Response response = given()
                .queryParam("t", track)
                .get("/api/v1/orders/track");

        response.then()
                .statusCode(200)
                .body("order", notNullValue());
    }

    @Test
    @DisplayName("Поиск заказа по несуществующему номеру выдает ошибку")
    public void reseatOfOrderByDefunctTrackReturnsError() {
        String defunctTrack = String.valueOf(new Random().nextInt(9999) + 1_000_000);

        given()
                .queryParam("t", defunctTrack)
                .get("/api/v1/orders/track")
                .then()
                .statusCode(404)
                .body("message", notNullValue());
    }

    @Test
    @DisplayName("Поиск заказа без номера выдает ошибку")
    public void reseatOfOrderWithoutTrackReturnsError() {
        given()
                .get("/api/v1/orders/track")
                .then()
                .statusCode(400)
                .body("message", notNullValue());
    }

    @AfterEach
    public void tearDown() {
        if (track != null) {
            cancelOrder(track);
        }
    }
}