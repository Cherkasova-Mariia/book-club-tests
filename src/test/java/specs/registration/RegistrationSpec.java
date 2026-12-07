package specs.registration;

import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;

import static io.restassured.RestAssured.with;
import static io.restassured.http.ContentType.JSON;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;

public class RegistrationSpec {

    public static RequestSpecification registrationRequestSpec = with()
            .log().all()
            .contentType(JSON)
            .basePath("/api/v1");

    public static ResponseSpecification successfulRegistrationResponseSpec = new ResponseSpecBuilder()
            .expectStatusCode(201)
            .expectBody(matchesJsonSchemaInClasspath("schemas/registration/successful_registration_response_schema.json"))
            .build();

    public static ResponseSpecification existingUserResponseSpec = new ResponseSpecBuilder()
            .expectStatusCode(400)
            .expectBody(matchesJsonSchemaInClasspath("schemas/registration/existing_user_registration_response_schema.json"))
            .build();

    public static RequestSpecification unsupportedMediaTypeRequestSpec = with()
            .log().all()
            .contentType("text/plain")
            .basePath("/api/v1");

    public static ResponseSpecification unsupportedMediaTypeResponseSpec = new ResponseSpecBuilder()
            .expectStatusCode(415)
            .build();

    public static RequestSpecification movedPermanentlyRequestSpec = with()
            .log().all()
            .contentType(JSON)
            .basePath("/api/v1")
            .redirects().follow(false);

    public static ResponseSpecification movedPermanentlyResponseSpec = new ResponseSpecBuilder()
            .expectStatusCode(301)
            .build();
}