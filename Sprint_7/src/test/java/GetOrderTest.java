import io.qameta.allure.Step;
import io.restassured.RestAssured;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static io.restassured.RestAssured.given;
import static org.hamcrest.core.IsEqual.equalTo;
import static org.hamcrest.core.IsNull.notNullValue;

public class GetOrderTest {

    private String courierId;
    private String orderTrack;

    @BeforeEach
    public void setUp() {
        RestAssured.baseURI = "https://qa-scooter.education-services.ru";
    }

    @Step("Создание курьера и получение id")
    private String createCourierAndGetId() {
        int pref = new Random().nextInt(9999);
        String login = "login_" + pref;
        String password = "password_" + pref;
        String firstname = "firstname_" + pref;

        Courier courier = new Courier(login, password, firstname);

        given()
                .header("Content-type", "application/json")
                .body(courier)
                .post("/api/v1/courier")
                .then()
                .statusCode(201);

        return given()
                .header("Content-type", "application/json")
                .body(courier)
                .post("/api/v1/courier/login")
                .then()
                .extract().path("id").toString();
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

    @Step("Удаление курьера")
    private void deleteCourierIfExists(String courierId) {
        if (courierId != null) {
            given().delete("/api/v1/courier/" + courierId);
        }
    }

    @Test
    @DisplayName("Успешное получение заказа курьером")
    public void getOrderByTrackForCourierSuccess() {
        courierId = createCourierAndGetId();
        orderTrack = createOrderAndGetTrack();

        String orderId = given()
                .queryParam("t", orderTrack)
                .get("/api/v1/orders/track")
                .then()
                .statusCode(200)
                .extract().path("order.id").toString();

        given()
                .queryParam("courierId", courierId)
                .put("/api/v1/orders/accept/" + orderId)
                .then()
                .statusCode(200)
                .body("ok", equalTo(true));
    }

    @Test
    @DisplayName("Передача заказа без ID курьера вызовет ошибку")
    public void getOrderByTrackWithoutIDCourierReturnsError() {
        orderTrack = createOrderAndGetTrack();

        String orderId = given()
                .queryParam("t", orderTrack)
                .get("/api/v1/orders/track")
                .then()
                .statusCode(200)
                .extract().path("order.id").toString();

        given()
                .put("/api/v1/orders/accept/" + orderId)
                .then()
                .statusCode(400)
                .body("message", notNullValue());
    }

    @Test
    @DisplayName("Передача заказа курьеру с несуществующим ID вызовет ошибку")
    public void getOrderByTrackForDefunctCourierIDReturnsError() {
        String defunctCourierId = String.valueOf(new Random().nextInt(9999) + 1000000);
        orderTrack = createOrderAndGetTrack();

        String orderId = given()
                .queryParam("t", orderTrack)
                .get("/api/v1/orders/track")
                .then()
                .statusCode(200)
                .extract().path("order.id").toString();

        given()
                .queryParam("courierId", defunctCourierId)
                .put("/api/v1/orders/accept/" + orderId)
                .then()
                .statusCode(404)
                .body("message", notNullValue());
    }

    @Test
    @DisplayName("Передача без ID заказа курьеру вызовет ошибку")
    public void getOrderWithoutTrackForCourierReturnsError() {
        courierId = createCourierAndGetId();

        given()
                .queryParam("courierId", courierId)
                .put("/api/v1/orders/accept/")
                .then()
                .statusCode(404);
    }

    @Test
    @DisplayName("Передача заказа с несуществующим треком вызовет ошибку")
    public void getOrderByDefunctTrackForCourierReturnsError() {
        courierId = createCourierAndGetId();
        String defunctTrack = String.valueOf(new Random().nextInt(9999) + 1000000);

        given()
                .queryParam("courierId", courierId)
                .put("/api/v1/orders/accept/" + defunctTrack)
                .then()
                .statusCode(404)
                .body("message", notNullValue());
    }

    @AfterEach
    public void tearDown() {
        if (orderTrack != null) {
            cancelOrder(orderTrack);
        }
        deleteCourierIfExists(courierId);
    }
}