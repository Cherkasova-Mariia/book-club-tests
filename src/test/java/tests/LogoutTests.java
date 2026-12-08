package tests;

import data.TestData;
import models.login.LoginBodyModel;
import models.logout.LogoutBodyModel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import specs.logout.LogoutSpec;

import static io.qameta.allure.Allure.step;
import static io.restassured.RestAssured.given;
import static specs.login.LoginSpec.loginRequestSpec;
import static specs.login.LoginSpec.successfulLoginResponseSpec;

@DisplayName("Тесты выхода из системы (Logout)")
public class LogoutTests extends TestBase {

    @Test
    @DisplayName("Успешный выход из системы")
    public void successfulLogoutTest() {
        LoginBodyModel loginData = new LoginBodyModel(TestData.VALID_USERNAME, TestData.VALID_PASSWORD);

        String refreshToken = step("Авторизация и получение refresh-токена", () ->
                given(loginRequestSpec)
                        .body(loginData)
                        .when()
                        .post("/auth/token/")
                        .then()
                        .spec(successfulLoginResponseSpec)
                        .extract().path("refresh")
        );

        step("Отправка запроса logout с refresh-токеном и проверка ответа (200)", () -> {
            LogoutBodyModel logoutData = new LogoutBodyModel(refreshToken);

            given(LogoutSpec.logoutRequestSpec)
                    .body(logoutData)
                    .when()
                    .post("/auth/logout/")
                    .then()
                    .spec(LogoutSpec.successfulLogoutResponseSpec);
        });
    }

    @Test
    @DisplayName("Выход с невалидным токеном")
    public void invalidTokenLogoutTest() {
        step("Попытка логаута со сломанным токеном (ожидаем ошибку 401)", () -> {
            LogoutBodyModel logoutData = new LogoutBodyModel(TestData.BROKEN_REFRESH_TOKEN);

            given(LogoutSpec.logoutRequestSpec)
                    .body(logoutData)
                    .when()
                    .post("/auth/logout/")
                    .then()
                    .spec(LogoutSpec.invalidTokenLogoutResponseSpec);
        });
    }

    @Test
    @DisplayName("Выход с пустым токеном")
    public void blankTokenLogoutTest() {
        step("Попытка логаута с пустым токеном (ожидаем ошибку 400)", () -> {
            LogoutBodyModel logoutData = new LogoutBodyModel("");

            given(LogoutSpec.logoutRequestSpec)
                    .body(logoutData)
                    .when()
                    .post("/auth/logout/")
                    .then()
                    .spec(LogoutSpec.blankTokenLogoutResponseSpec);
        });
    }

    @Test
    @DisplayName("Выход с токеном неверного типа (access вместо refresh)")
    public void wrongTokenTypeLogoutTest() {
        LoginBodyModel loginData = new LoginBodyModel(TestData.VALID_USERNAME, TestData.VALID_PASSWORD);

        String accessToken = step("Авторизация и получение access-токена", () ->
                given(loginRequestSpec)
                        .body(loginData)
                        .when()
                        .post("/auth/token/")
                        .then()
                        .spec(successfulLoginResponseSpec)
                        .extract().path("access")
        );

        step("Попытка логаута с access-токеном (ожидаем ошибку типа токена)", () -> {
            LogoutBodyModel logoutData = new LogoutBodyModel(accessToken);

            given(LogoutSpec.logoutRequestSpec)
                    .body(logoutData)
                    .when()
                    .post("/auth/logout/")
                    .then()
                    .spec(LogoutSpec.wrongTokenTypeLogoutResponseSpec);
        });
    }
}