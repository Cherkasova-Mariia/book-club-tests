package tests;

import models.login.LoginBodyModel;
import models.registration.ExistingUserResponseModel;
import models.registration.RegistrationBodyModel;
import models.registration.SuccessfulRegistrationResponseModel;
import models.registration.model_examples.records.RegistrationBodyRecordsModel;
import net.datafaker.Faker;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import specs.registration.RegistrationSpec;

import static io.qameta.allure.Allure.step; // <-- Добавлен импорт
import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.notNullValue;

@DisplayName("Тесты регистрации пользователя")
public class RegistrationTests extends TestBase {

    String username;
    String password;
    Faker faker = new Faker();

    @BeforeEach
    public void prepareTestData() {
        username = faker.name().firstName() + System.currentTimeMillis();
        password = faker.name().firstName();
    }

    @Test
    @DisplayName("Успешная регистрация нового пользователя")
    public void successfulRegistrationTest() {
        RegistrationBodyModel registrationData = new RegistrationBodyModel(username, password);

        SuccessfulRegistrationResponseModel registrationResponse = step("Регистрация нового пользователя", () ->
                given(RegistrationSpec.registrationRequestSpec)
                        .body(registrationData)
                        .when()
                        .post("/users/register/")
                        .then()
                        .spec(RegistrationSpec.successfulRegistrationResponseSpec)
                        .body("id", notNullValue())
                        .body("username", notNullValue())
                        .body("remoteAddr", notNullValue())
                        .extract()
                        .as(SuccessfulRegistrationResponseModel.class)
        );

        step("Проверка данных зарегистрированного пользователя", () -> {
            assertThat(registrationResponse.id()).isGreaterThan(0);
            assertThat(registrationResponse.username()).isEqualTo(username);
            assertThat(registrationResponse.firstName()).isEqualTo("");
            assertThat(registrationResponse.lastName()).isEqualTo("");
            assertThat(registrationResponse.email()).isEqualTo("");

            String ipAddrRegexp = "^((25[0-5]|2[0-4]\\d|1\\d\\d|[1-9]?\\d)\\.){3}"
                    + "(25[0-5]|2[0-4]\\d|1\\d\\d|[1-9]?\\d)$";
            assertThat(registrationResponse.remoteAddr()).matches(ipAddrRegexp);
        });
    }

    @Test
    @DisplayName("Регистрация уже существующего пользователя")
    public void existingUserWrongRegistrationTest() {
        RegistrationBodyModel registrationData = new RegistrationBodyModel(username, password);

        step("Первичная регистрация пользователя", () ->
                given(RegistrationSpec.registrationRequestSpec)
                        .body(registrationData)
                        .when()
                        .post("/users/register/")
                        .then()
                        .spec(RegistrationSpec.successfulRegistrationResponseSpec)
        );

        ExistingUserResponseModel secondRegistrationResponse = step("Повторная регистрация (ожидаем ошибку 400)", () ->
                given(RegistrationSpec.registrationRequestSpec)
                        .body(registrationData)
                        .when()
                        .post("/users/register/")
                        .then()
                        .spec(RegistrationSpec.existingUserResponseSpec)
                        .body("username", notNullValue())
                        .extract()
                        .as(ExistingUserResponseModel.class)
        );

        step("Проверка текста ошибки о существующем пользователе", () -> {
            String expectedError = "A user with that username already exists.";
            String actualError = secondRegistrationResponse.username().get(0);
            assertThat(actualError).isEqualTo(expectedError);
        });
    }

    @Test
    @DisplayName("Регистрация с неподдерживаемым Content-Type")
    public void unsupportedMediaTypeTest() {
        LoginBodyModel loginData = new LoginBodyModel(username, password);

        step("Регистрация с Content-Type text/plain (ожидаем ошибку 415)", () ->
                given(RegistrationSpec.unsupportedMediaTypeRequestSpec)
                        .body(loginData.toString())
                        .when()
                        .post("/users/register/")
                        .then()
                        .spec(RegistrationSpec.unsupportedMediaTypeResponseSpec)
                        .body("detail", containsString("Unsupported media type"))
        );
    }

    @Test
    @DisplayName("Запрос регистрации без слэша на конце (301)")
    public void movedPermanentlyTest() {
        RegistrationBodyRecordsModel data = new RegistrationBodyRecordsModel(username, password);

        step("Запрос регистрации без слэша на конце (ожидаем редирект 301)", () ->
                given(RegistrationSpec.movedPermanentlyRequestSpec)
                        .body(data)
                        .when()
                        .post("/users/register")
                        .then()
                        .spec(RegistrationSpec.movedPermanentlyResponseSpec)
        );
    }
}