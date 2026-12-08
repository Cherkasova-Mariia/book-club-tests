package tests;

import data.TestData;
import models.login.LoginBodyModel;
import models.logout.LogoutBodyModel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import specs.logout.LogoutSpec;

import static io.restassured.RestAssured.given;
import static specs.login.LoginSpec.loginRequestSpec;
import static specs.login.LoginSpec.successfulLoginResponseSpec;

@DisplayName("Тесты выхода из системы (Logout)")
public class LogoutTests extends TestBase {

    @Test
    @DisplayName("Успешный выход из системы")
    public void successfulLogoutTest() {
        LoginBodyModel loginData = new LoginBodyModel(TestData.VALID_USERNAME, TestData.VALID_PASSWORD);

        String refreshToken = given(loginRequestSpec)
                .body(loginData)
                .when()
                .post("/auth/token/")
                .then()
                .spec(successfulLoginResponseSpec)
                .extract().path("refresh");

        LogoutBodyModel logoutData = new LogoutBodyModel(refreshToken);

        given(LogoutSpec.logoutRequestSpec)
                .body(logoutData)
                .when()
                .post("/auth/logout/")
                .then()
                .spec(LogoutSpec.successfulLogoutResponseSpec);
    }

    @Test
    @DisplayName("Выход с невалидным токеном")
    public void invalidTokenLogoutTest() {
        LogoutBodyModel logoutData = new LogoutBodyModel(TestData.BROKEN_REFRESH_TOKEN);

        given(LogoutSpec.logoutRequestSpec)
                .body(logoutData)
                .when()
                .post("/auth/logout/")
                .then()
                .spec(LogoutSpec.invalidTokenLogoutResponseSpec);
    }

    @Test
    @DisplayName("Выход с пустым токеном")
    public void blankTokenLogoutTest() {
        LogoutBodyModel logoutData = new LogoutBodyModel("");

        given(LogoutSpec.logoutRequestSpec)
                .body(logoutData)
                .when()
                .post("/auth/logout/")
                .then()
                .spec(LogoutSpec.blankTokenLogoutResponseSpec);
    }

    @Test
    @DisplayName("Выход с токеном неверного типа (access вместо refresh)")
    public void wrongTokenTypeLogoutTest() {
        LoginBodyModel loginData = new LoginBodyModel(TestData.VALID_USERNAME, TestData.VALID_PASSWORD);

        String accessToken = given(loginRequestSpec)
                .body(loginData)
                .when()
                .post("/auth/token/")
                .then()
                .spec(successfulLoginResponseSpec)
                .extract().path("access");

        LogoutBodyModel logoutData = new LogoutBodyModel(accessToken);

        given(LogoutSpec.logoutRequestSpec)
                .body(logoutData)
                .when()
                .post("/auth/logout/")
                .then()
                .spec(LogoutSpec.wrongTokenTypeLogoutResponseSpec);
    }
}