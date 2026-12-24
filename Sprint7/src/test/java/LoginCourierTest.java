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

public class LoginCourierTest {

    private String login;
    private String password;
    private String firstName;

    @BeforeEach
    public void setUp() {
        RestAssured.baseURI = "https://qa-scooter.education-services.ru";
        int pref = new Random().nextInt(999);
        login = "courier_" + pref;
        password = "password_" + pref;
        firstName = "firstName_" + pref;
    }

    @Step("Авторизация курьера")
    private Response login(String login, String password) {
        return given()
                .header("Content-type", "application/json")
                .body(new Courier(login, password))
                .post("/api/v1/courier/login");
    }

    @Step("Создание курьера")
    private void createCourier() {
        given()
                .header("Content-type", "application/json")
                .body(new Courier(login, password, firstName))
                .post("/api/v1/courier")
                .then()
                .statusCode(201);
    }

    @Step("Удаление курьера")
    private void deleteCourierIfExists() {
        String id = given()
                .header("Content-type", "application/json")
                .body(new Courier(login, password))
                .post("/api/v1/courier/login")
                .then()
                .extract().path("id");

        if (id != null) {
            given().delete("/api/v1/courier/" + id);
        }
    }

    @Test
    @DisplayName("Курьер может успешно авторизоваться в системе")
    public void loginCourierSuccess() {
        createCourier();

        login(login, password)
                .then()
                .statusCode(200)
                .body("id", notNullValue());
    }

    @Test
    @DisplayName("Авторизация без пароля возвращает ошибку")
    public void loginCourierWithoutPasswordReturnsError() {
        login(login, null)
                .then()
                .statusCode(400)
                .body("message", notNullValue());
    }

    @Test
    @DisplayName("Авторизация без логина возвращает ошибку")
    public void loginCourierWithoutLoginReturnsError() {
        login(null, password)
                .then()
                .statusCode(400)
                .body("message", notNullValue());
    }

    @Test
    @DisplayName("Авторизация с неверным паролем возвращает ошибку")
    public void loginCourierWithWrongPasswordReturnsError() {
        createCourier();

        String wrongPassword = "new_password_" + new Random().nextInt(999);

        login(login, wrongPassword)
                .then()
                .statusCode(404)
                .body("message", notNullValue());
    }

    @Test
    @DisplayName("Авторизация под несуществующим пользователем возвращает ошибку")
    public void loginCourierWithDefunctLoginReturnsError() {
        String defunctLogin = "defunct_" + new Random().nextInt(999);

        login(defunctLogin, password)
                .then()
                .statusCode(404)
                .body("message", notNullValue());
    }

    @AfterEach
    public void tearDown() {
        deleteCourierIfExists();
    }
}