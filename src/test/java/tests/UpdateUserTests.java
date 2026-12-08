package tests;

import models.login.LoginBodyModel;
import models.update.UpdateUserBodyModel;
import models.update.UpdateUserResponseModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import specs.update.UpdateUserSpec;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static specs.login.LoginSpec.loginRequestSpec;
import static specs.login.LoginSpec.successfulLoginResponseSpec;

public class UpdateUserTests extends TestBase {

    String username = "MariiaCh";
    String password = "qwerty123";
    String accessToken;

    @BeforeEach
    public void getToken() {
        LoginBodyModel loginData = new LoginBodyModel(username, password);

        accessToken = given(loginRequestSpec)
                .body(loginData)
                .when()
                .post("/auth/token/")
                .then()
                .spec(successfulLoginResponseSpec)
                .extract().path("access");
    }

    @Test
    public void successfulPutUpdateTest() {
        UpdateUserBodyModel updateData = new UpdateUserBodyModel(
                username,
                "Maria",
                "Cherkasova",
                "maria.ch@example.com"
        );

        UpdateUserResponseModel response = given(UpdateUserSpec.updateUserRequestSpec)
                .header("Authorization", "Bearer " + accessToken)
                .body(updateData)
                .when()
                .put("/users/me/")
                .then()
                .spec(UpdateUserSpec.successfulUpdateUserResponseSpec)
                .extract().as(UpdateUserResponseModel.class);

        assertThat(response.firstName()).isEqualTo("Maria");
        assertThat(response.lastName()).isEqualTo("Cherkasova");
        assertThat(response.email()).isEqualTo("maria.ch@example.com");
    }


    @Test
    public void successfulPatchUpdateTest() {
        // Создаем словарь (Map) только с теми полями, которые хотим изменить
        Map<String, Object> updateData = new HashMap<>();
        updateData.put("firstName", "Maria");
        updateData.put("email", "maria.patch@example.com");

        UpdateUserResponseModel response = given(UpdateUserSpec.updateUserRequestSpec)
                .header("Authorization", "Bearer " + accessToken)
                .body(updateData)
                .when()
                .patch("/users/me/")
                .then()
                .spec(UpdateUserSpec.successfulUpdateUserResponseSpec)
                .extract().as(UpdateUserResponseModel.class);

        assertThat(response.firstName()).isEqualTo("Maria");
        assertThat(response.email()).isEqualTo("maria.patch@example.com");
    }

    @Test
    public void unauthorizedUpdateUserTest() {
        // Создаем валидные данные
        UpdateUserBodyModel updateData = new UpdateUserBodyModel(
                username, "Maria", "Cherkasova", "maria@example.com"
        );

        given(UpdateUserSpec.updateUserRequestSpec)

                .body(updateData)
                .when()
                .put("/users/me/")
                .then()
                .spec(UpdateUserSpec.unauthorizedUpdateUserResponseSpec); // Ожидаем 401
    }

    @Test
    public void invalidEmailPatchUpdateTest() {

        Map<String, Object> updateData = new HashMap<>();
        updateData.put("email", "invalid-email-format");

        given(UpdateUserSpec.updateUserRequestSpec)
                .header("Authorization", "Bearer " + accessToken)
                .body(updateData)
                .when()
                .patch("/users/me/")
                .then()
                .spec(UpdateUserSpec.invalidEmailUpdateUserResponseSpec);
    }
}