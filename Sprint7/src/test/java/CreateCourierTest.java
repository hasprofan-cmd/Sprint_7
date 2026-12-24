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
import static org.hamcrest.core.IsNull.notNullValue;

public class CreateCourierTest {

    private String login;
    private String password;
    private String firstName;

    @BeforeEach
    public void setUp() {
        RestAssured.baseURI = "https://qa-scooter.education-services.ru";
        login = "courier_" + new Random().nextInt(9999);
        password = "password_" + new Random().nextInt(9999);
        firstName = "firstName_" + new Random().nextInt(9999);
    }

    @Step("Создание курьера")
    public Response createCourier(Courier courier) {
        return given()
                .header("Content-type", "application/json")
                .body(courier)
                .when()
                .post("/api/v1/courier");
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
    @DisplayName("Успешное создание курьера")
    public void createCourierSuccess() {
        Response response = createCourier(new Courier(login, password, firstName));

        response.then()
                .statusCode(201)
                .body("ok", equalTo(true));
    }

    @Test
    @DisplayName("Создание дубля курьера выдает ошибку")
    public void createDuplicateCourierReturnsError() {
        createCourier(new Courier(login, password, firstName)).then().statusCode(201);

        createCourier(new Courier(login, password, firstName))
                .then()
                .statusCode(409)
                .body("message", notNullValue());
    }

    @Test
    @DisplayName("Создание курьера без обязательного поля login выдает ошибку")
    public void createCourierWithoutLoginReturnsError() {
        Response response = createCourier(new Courier(null, password, firstName));

        response.then()
                .statusCode(400)
                .body("message", notNullValue());
    }

    @Test
    @DisplayName("Создание курьера с повторяющимся логином выдает ошибку")
    public void createCourierWithExistingLoginReturnsError() {
        createCourier(new Courier(login, password, firstName)).then().statusCode(201);

        String newPassword = "new_password_" + new Random().nextInt(9999);
        String newFirstName = "new_name_" + new Random().nextInt(9999);

        createCourier(new Courier(login, newPassword, newFirstName))
                .then()
                .statusCode(409)
                .body("message", notNullValue());
    }

    @AfterEach
    public void tearDown() {
        deleteCourierIfExists();
    }
}