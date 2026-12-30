import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static io.restassured.RestAssured.given;
import static org.hamcrest.core.IsEqual.equalTo;

public class DeleteCourierTest {

    private String login;
    private String password;
    private String firstName;
    private Integer courierId;

    @BeforeEach
    public void setUp() {
        RestAssured.baseURI = "https://qa-scooter.education-services.ru";
        login = "courier_" + new Random().nextInt(9999);
        password = "password_" + new Random().nextInt(9999);
        firstName = "firstName_" + new Random().nextInt(9999);
    }

    @Step("Создание курьера и получение его ID")
    private Integer createCourierAndGetId() {
        Courier courier = new Courier(login, password, firstName);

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
                .extract().path("id");
    }

    @Step("Удаление курьера")
    public void deleteCourierIfExists() {
        Response loginResponse = given()
                .header("Content-type", "application/json")
                .body(new Courier(login, password))
                .post("/api/v1/courier/login");

        if (loginResponse.statusCode() == 200) {
            Integer id = loginResponse.then().extract().path("id");
            given().delete("/api/v1/courier/" + id);
        }
    }

    @Test
    @DisplayName("Успешное удаление курьера")
    public void deleteCourierSuccess() {
        courierId = createCourierAndGetId();

        given()
                .delete("/api/v1/courier/" + courierId)
                .then()
                .statusCode(200)
                .body("ok", equalTo(true));
    }

    @Test
    @DisplayName("Неуспешное удаление курьера возвращает соответствующую ошибку")
    public void deleteCourierReturnsError() {
        courierId = createCourierAndGetId();
        int wrongId = courierId + 1000000;

        given()
                .delete("/api/v1/courier/" + wrongId)
                .then()
                .statusCode(404);
    }

    @Test
    @DisplayName("Удаление без указания ID курьера возвращает соответствующую ошибку")
    public void deleteCourierWithoutIdReturnsError() {
        given()
                .delete("/api/v1/courier/")
                .then()
                .statusCode(404);
    }

    @Test
    @DisplayName("Удаление с указанием несуществующего ID курьера возвращает соответствующую ошибку")
    public void deleteCourierDefunctIdReturnsError() {
        int defunctId = new Random().nextInt(9999) + 1000000;

        given()
                .delete("/api/v1/courier/" + defunctId)
                .then()
                .statusCode(404);
    }

    @AfterEach
    public void tearDown() {
        deleteCourierIfExists();
    }
}