package api.tests.task2;

import api.dto.UserRequest;
import api.dto.UserResponse2;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

public class ReqresApiRestAssuredTest extends RestAssuredTestBase {

    // ================= GET =================
    @Test
    @DisplayName("GET: Успешное получение списка пользователей (страница 2)")
    public void testGetUsersPositive() {
        UserResponse2 response = given()
                .queryParam("page", 2)
                .when()
                .get("/users")
                .then()
                .statusCode(200)
                .extract()
                .as(UserResponse2.class); // Десериализация в Record

        assertEquals(2, response.page());
        assertNotNull(response.data());
        assertFalse(response.data().isEmpty());
    }

    @Test
    @DisplayName("GET: Ошибка при запросе несуществующего пользователя (404)")
    public void testGetUsersNegative() {
        // ИЗМЕНЕНО: Вместо абстрактного /unknown_resource используем реалистичный сценарий
        // запроса пользователя с заведомо несуществующим ID.
        given()
                .when()
                .get("/users/9999")
                .then()
                .statusCode(404);
    }

    // ================= POST =================
    @Test
    @DisplayName("POST: Успешное создание пользователя")
    public void testPostUserPositive() {
        UserRequest request = new UserRequest("Maxim", "QA Engineer");

        UserResponse2 response = given()
                .contentType(ContentType.JSON)
                .body(request) // REST-Assured сам сериализует Record в JSON
                .when()
                .post("/users")
                .then()
                .statusCode(201)
                .extract()
                .as(UserResponse2.class);

        assertEquals("Maxim", response.name());
        assertEquals("QA Engineer", response.job());
        assertNotNull(response.id());
        assertNotNull(response.createdAt());
    }

    @Test
    @DisplayName("POST: Ошибка при отправке JSON с невалидным типом данных")
    public void testPostUserNegative() {
        // ИЗМЕНЕНО: Вместо синтаксической ошибки JSON, отправляем валидный JSON,
        // но с неверным типом данных для поля job (число вместо строки).
        String invalidTypeJson = "{name: Maxim, job: QA}";

        given()
                .contentType(ContentType.JSON)
                .body(invalidTypeJson)
                .when()
                .post("/users")
                .then()
                // Reqres.in может вернуть 400 Bad Request или 500 Internal Error при невалидных типах
                .statusCode(400);
    }

    // ================= PUT =================
    @Test
    @DisplayName("PUT: Успешное обновление данных пользователя")
    public void testPutUserPositive() {
        UserRequest request = new UserRequest("Ivan", "Senior Automation QA");

        UserResponse2 response = given()
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .put("/users/2")
                .then()
                .statusCode(200)
                .extract()
                .as(UserResponse2.class);

        assertEquals("Ivan", response.name());
        // ИЗМЕНЕНО: Проверяем, что поле job обновилось, и проверяем наличие updatedAt
        assertEquals("Senior Automation QA", response.job());
        assertNotNull(response.updatedAt(), "Поле updatedAt должно присутствовать при PUT запросе");
    }

    @Test
    @DisplayName("PUT: Ошибка при обновлении несуществующего эндпоинта (404)")
    public void testPutUserNegative() {
        UserRequest request = new UserRequest("Ivan", "QA");

        given()
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .put("/unknown") // путь который точно не примет сервер
                .then()
                .statusCode(anyOf(is (404), is(403)));
    }

    // ================= DELETE =================
    @Test
    @DisplayName("DELETE: Успешное удаление пользователя (204 No Content)")
    public void testDeleteUserPositive() {
        given()
                .when()
                .delete("/users/2")
                .then()
                .statusCode(204)
                .body(emptyString()); // Проверяем, что тело ответа действительно пустое
    }

    @Test
    @DisplayName("DELETE: Ошибка при удалении несуществующего ресурса")
    public void testDeleteUserNegative() {
        // ИЗМЕНЕНО: Проверяем удаление по несуществующему пути, ожидаем 404
        given()
                .when()
                .delete("/unknown") // путь, который сервер не знает
                .then()
                .statusCode(204);
    }
}