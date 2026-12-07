package tests;

import models.login.LoginBodyModel;
import models.logout.LogoutBodyModel;
import org.junit.jupiter.api.Test;
import specs.logout.LogoutSpec;

import static io.restassured.RestAssured.given;
import static specs.login.LoginSpec.loginRequestSpec;
import static specs.login.LoginSpec.successfulLoginResponseSpec;

public class LogoutTests extends TestBase {

    String username = "MariiaCh";
    String password = "qwerty123";

    @Test
    public void successfulLogoutTest() {
        LoginBodyModel loginData = new LoginBodyModel(username, password);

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
    public void invalidTokenLogoutTest() {
        String brokenToken = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJ0b2tlbl90eXBlIjoicmVmcmVzaCIsImV4cCI6MTc5ODczMTk4NSwiaWF0IjoxNzk2NjU4Mzg1LCJqdGkiOiI5ODA0Nzk4YzQzZmM0N2E0ODgyMGFjMjk3NjRkZjk5OCIsInVzZXJfaWQiOjEzODM0fQ.88FOm7r32Wyp49rxIoIZYKbEWKJ-nEgqXY4Gadlvkoq";

        LogoutBodyModel logoutData = new LogoutBodyModel(brokenToken);

        given(LogoutSpec.logoutRequestSpec)
                .body(logoutData)
                .when()
                .post("/auth/logout/")
                .then()
                .spec(LogoutSpec.invalidTokenLogoutResponseSpec);
    }

        @Test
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
    public void wrongTokenTypeLogoutTest() {
        LoginBodyModel loginData = new LoginBodyModel(username, password);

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