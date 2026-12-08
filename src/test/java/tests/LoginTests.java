package tests;

import data.TestData;
import models.login.LoginBodyModel;
import models.login.SuccessfulLoginResponseModel;
import models.login.WrongCredentialsLoginResponseModel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.qameta.allure.Allure.step; // <-- Добавлен импорт для шагов
import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static specs.login.LoginSpec.*;

@DisplayName("Тесты авторизации")
public class LoginTests extends TestBase {

    @Test
    @DisplayName("Успешная авторизация")
    public void successfulLoginTest() {
        LoginBodyModel loginData = new LoginBodyModel(TestData.VALID_USERNAME, TestData.VALID_PASSWORD);

        SuccessfulLoginResponseModel loginResponse = step("Авторизация и получение токенов", () ->
                given(loginRequestSpec)
                        .body(loginData)
                        .when()
                        .post("/auth/token/")
                        .then()
                        .spec(successfulLoginResponseSpec)
                        .extract().as(SuccessfulLoginResponseModel.class)
        );

        step("Проверка структуры и валидности токенов", () -> {
            String actualAccess = loginResponse.access();
            String actualRefresh = loginResponse.refresh();

            assertThat(actualAccess).startsWith(TestData.TOKEN_PREFIX);
            assertThat(actualRefresh).startsWith(TestData.TOKEN_PREFIX);
            assertThat(actualAccess).isNotEqualTo(actualRefresh);
        });
    }

    @Test
    @DisplayName("Авторизация с неверным паролем")
    public void wrongCredentialsLoginTest() {
        LoginBodyModel loginData = new LoginBodyModel(TestData.VALID_USERNAME, TestData.WRONG_PASSWORD);

        WrongCredentialsLoginResponseModel loginResponse = step("Попытка авторизации с неверным паролем", () ->
                given(loginRequestSpec)
                        .body(loginData)
                        .when()
                        .post("/auth/token/")
                        .then()
                        .spec(wrongCredentialsLoginResponseSpec)
                        .extract().as(WrongCredentialsLoginResponseModel.class)
        );

        step("Проверка текста ошибки", () -> {
            String expectedDetailError = "Invalid username or password.";
            String actualDetailError = loginResponse.detail();

            assertThat(actualDetailError).isEqualTo(expectedDetailError);
        });
    }

    @Test
    @DisplayName("Авторизация с пустым паролем")
    public void blankPasswordLoginTest() {
        LoginBodyModel loginData = new LoginBodyModel(TestData.VALID_USERNAME, "");

        step("Авторизация с пустым паролем (ожидаем ошибку 400)", () ->
                given(loginRequestSpec)
                        .body(loginData)
                        .when()
                        .post("/auth/token/")
                        .then()
                        .spec(blankPasswordResponseSpec)
        );
    }

    @Test
    @DisplayName("Авторизация с пустым логином")
    public void blankUsernameLoginTest() {
        LoginBodyModel loginData = new LoginBodyModel("", TestData.VALID_PASSWORD);

        step("Авторизация с пустым логином (ожидаем ошибку 400)", () ->
                given(loginRequestSpec)
                        .body(loginData)
                        .when()
                        .post("/auth/token/")
                        .then()
                        .spec(blankUsernameResponseSpec)
        );
    }
}