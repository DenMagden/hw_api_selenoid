package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;
import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.startsWith;

public class WdHubStatusTests extends TestBase {

    @Nested
    @DisplayName("Проверка статуса - позитивные сценарии")
    class Positive {

        @Test
        @DisplayName("Ответ соответствует JSON Schema")
        public void schemaTest() {
            authorizedRequest()
                    .when()
                    .get("/wd/hub/status")
                    .then()
                    .log().all()
                    .statusCode(200)
                    .body(matchesJsonSchemaInClasspath("schemas/status_response_schema.json"));
        }

        @Test
        @DisplayName("Проверка, что selenoid доступен")
        public void readyTrueTest() {
            authorizedRequest()
                    .when()
                    .get("/wd/hub/status")
                    .then()
                    .log().all()
                    .statusCode(200)
                    .body("value.ready", is(true));
        }

        @Test
        @DisplayName("Сообщение начинается с Selenoid и содержит built at")
        public void messageTextTest() {
            authorizedRequest()
                    .when()
                    .get("/wd/hub/status")
                    .then()
                    .log().body()
                    .statusCode(200)
                    .body("value.message", startsWith("Selenoid"))
                    .body("value.message", containsString("built at"));
        }

    }

    @Nested
    @DisplayName("Проверка статуса - негативные сценарии")
    class Negative {

        static Stream<Arguments> wrongLoginPassword() {
            return Stream.of(
                    Arguments.of("не указаны логин и пароль", "", ""),
                    Arguments.of("указаны неверные логин и пароль", "useruser", "12345")
            );
        }

        @ParameterizedTest(name = "{0}")
        @DisplayName("Авторизация не пройдена, если")
        @MethodSource("wrongLoginPassword")
        public void unauthorizedStatusTest(String scenario, String login, String password) {
            given()
                    .log().all()
                    .auth().basic(login, password)
                    .when()
                    .get("/wd/hub/status")
                    .then()
                    .log().all()
                    .statusCode(401);
        }

        @Test
        @DisplayName("Несуществующий адрес возвращает ошибку 404")
        void notFoundTest() {
            authorizedRequest()
                    .when()
                    .get("/err")
                    .then()
                    .statusCode(404);
        }
    }
}
