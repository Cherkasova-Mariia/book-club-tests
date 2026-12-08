package tests;

import data.TestData;
import models.login.LoginBodyModel;
import models.update.UpdateUserBodyModel;
import models.update.UpdateUserResponseModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import specs.BaseSpec;
import specs.update.UpdateUserSpec;

import java.util.HashMap;
import java.util.Map;

import static io.qameta.allure.Allure.step; // <-- Добавлен импорт
import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static specs.login.LoginSpec.loginRequestSpec;
import static specs.login.LoginSpec.successfulLoginResponseSpec;

@DisplayName("Тесты обновления профиля пользователя")
public class UpdateUserTests extends TestBase {

    String accessToken;

    @BeforeEach
    public void getToken() {

        accessToken = step("Авторизация и получение access-токена", () -> {
            LoginBodyModel loginData = new LoginBodyModel(TestData.VALID_USERNAME, TestData.VALID_PASSWORD);
            return given(loginRequestSpec)
                    .body(loginData)
                    .when()
                    .post("/auth/token/")
                    .then()
                    .spec(successfulLoginResponseSpec)
                    .extract().path("access");
        });
    }

    @Test
    @DisplayName("Успешное полное обновление профиля (PUT)")
    public void successfulPutUpdateTest() {

        UpdateUserResponseModel response = step("Отправка PUT-запроса на обновление профиля", () -> {
            UpdateUserBodyModel updateData = new UpdateUserBodyModel(
                    TestData.VALID_USERNAME,
                    TestData.NEW_FIRST_NAME,
                    TestData.NEW_LAST_NAME,
                    TestData.NEW_EMAIL
            );

            return given(UpdateUserSpec.updateUserRequestSpec)
                    .header("Authorization", "Bearer " + accessToken)
                    .body(updateData)
                    .when()
                    .put("/users/me/")
                    .then()
                    .spec(UpdateUserSpec.successfulUpdateUserResponseSpec)
                    .extract().as(UpdateUserResponseModel.class);
        });


        step("Проверка обновленных данных", () -> {
            assertThat(response.firstName()).isEqualTo(TestData.NEW_FIRST_NAME);
            assertThat(response.lastName()).isEqualTo(TestData.NEW_LAST_NAME);
            assertThat(response.email()).isEqualTo(TestData.NEW_EMAIL);
        });
    }

    @Test
    @DisplayName("Успешное частичное обновление профиля (PATCH)")
    public void successfulPatchUpdateTest() {

        UpdateUserResponseModel response = step("Отправка PATCH-запроса на частичное обновление профиля", () -> {
            Map<String, Object> updateData = new HashMap<>();
            updateData.put("firstName", TestData.NEW_FIRST_NAME);
            updateData.put("email", TestData.PATCH_EMAIL);

            return given(UpdateUserSpec.updateUserRequestSpec)
                    .header("Authorization", "Bearer " + accessToken)
                    .body(updateData)
                    .when()
                    .patch("/users/me/")
                    .then()
                    .spec(UpdateUserSpec.successfulUpdateUserResponseSpec)
                    .extract().as(UpdateUserResponseModel.class);
        });


        step("Проверка частично обновленных данных", () -> {
            assertThat(response.firstName()).isEqualTo(TestData.NEW_FIRST_NAME);
            assertThat(response.email()).isEqualTo(TestData.PATCH_EMAIL);
        });
    }

    @Test
    @DisplayName("Обновление профиля без авторизации")
    public void unauthorizedUpdateUserTest() {

        step("Попытка обновления профиля без токена авторизации (ожидаем 401)", () -> {
            UpdateUserBodyModel updateData = new UpdateUserBodyModel(
                    TestData.VALID_USERNAME, TestData.NEW_FIRST_NAME, TestData.NEW_LAST_NAME, TestData.NEW_EMAIL
            );

            given(UpdateUserSpec.updateUserRequestSpec)
                    .body(updateData)
                    .when()
                    .put("/users/me/")
                    .then()
                    .spec(BaseSpec.unauthorizedResponseSpec);
        });
    }

    @Test
    @DisplayName("Обновление профиля с невалидным email")
    public void invalidEmailPatchUpdateTest() {

        step("Попытка обновления профиля с невалидным email (ожидаем 400)", () -> {
            Map<String, Object> updateData = new HashMap<>();
            updateData.put("email", TestData.INVALID_EMAIL);

            given(UpdateUserSpec.updateUserRequestSpec)
                    .header("Authorization", "Bearer " + accessToken)
                    .body(updateData)
                    .when()
                    .patch("/users/me/")
                    .then()
                    .spec(UpdateUserSpec.invalidEmailUpdateUserResponseSpec);
        });
    }
}