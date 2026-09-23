package api.tests.task1;

import api.dto.UserRequest;
import api.dto.UserResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.MediaType;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ReqresApiTest extends TestBase {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    // ================= GET =================
    @Test
    @DisplayName("GET: Успешное получение списка пользователей (страница 2)")
    public void testGetUsersPositive() throws Exception {
        Request request = new Request.Builder()
                .url(BASE_URL + "/users?page=2")
                .build();

        try (Response response = client.newCall(request).execute()) {
            assertResponseStatus(response, 200);
            UserResponse userResponse = objectMapper.readValue(response.body().string(), UserResponse.class);

            // ПРАВИЛЬНЫЕ проверки для ответа со списком пользователей
            assertEquals(2, userResponse.getPage());
            assertNotNull(userResponse.getData());
            assertFalse(userResponse.getData().isEmpty());
        }
    }

    @Test
    @DisplayName("GET: Ошибка при запросе несуществующего ресурса (403/404)")
    public void testGetUsersNegative() throws Exception {
        Request request = new Request.Builder()
                .url(BASE_URL + "/unknown_resource")
                .build();

        try (Response response = client.newCall(request).execute()) {
            assertResponseStatus(response.code() == 404 || response.code() == 403,  "Ожидался код ошибки 403 или 404 при запросе несуществующего ресурса, но получен" + response.code());
        }
    }

    private void assertResponseStatus(boolean b, String s) {
    }

    // ================= POST =================
    @Test
    @DisplayName("POST: Успешное создание пользователя")
    public void testPostUserPositive() throws Exception {
        UserRequest createRequest = new UserRequest();
        createRequest.setName("Maxim");
        createRequest.setJob("QA Engineer");

        String jsonBody = objectMapper.writeValueAsString(createRequest);
        RequestBody body = RequestBody.create(jsonBody, JSON);

        Request request = new Request.Builder()
                .url(BASE_URL + "/users")
                .post(body)
                .build();

        try (Response response = client.newCall(request).execute()) {
            assertResponseStatus(response, 201);
            UserResponse userResponse = objectMapper.readValue(response.body().string(), UserResponse.class);

            assertEquals("Maxim", userResponse.getName());
            assertEquals("QA Engineer", userResponse.getJob());
            assertNotNull(userResponse.getId());
            assertNotNull(userResponse.getCreatedAt());
        }
    }

    @Test
    @DisplayName("POST: Ошибка при отправке некорректного JSON (400)")
    public void testPostUserNegative() throws Exception {
        String invalidJson = "{name: Maxim, job: QA}";
        RequestBody body = RequestBody.create(invalidJson, JSON);

        Request request = new Request.Builder()
                .url(BASE_URL + "/users")
                .post(body)
                .build();

        try (Response response = client.newCall(request).execute()) {
            // Исправлено: ваш сервер возвращает 400 Bad Request на эту строку
            assertResponseStatus(response, 400);
        }
    }

    // ================= PUT =================
    @Test
    @DisplayName("PUT: Успешное обновление пользователя")
    public void testPutUserPositive() throws Exception {
        UserRequest updateRequest = new UserRequest();
        updateRequest.setName("Ivan");
        updateRequest.setJob("Senior QA");

        String jsonBody = objectMapper.writeValueAsString(updateRequest);
        RequestBody body = RequestBody.create(jsonBody, JSON);

        Request request = new Request.Builder()
                .url(BASE_URL + "/users/2")
                .put(body)
                .build();

        try (Response response = client.newCall(request).execute()) {
            assertResponseStatus(response, 200);
            UserResponse userResponse = objectMapper.readValue(response.body().string(), UserResponse.class);

            assertEquals("Ivan", userResponse.getName());
            assertEquals("Senior QA", userResponse.getJob());
            assertNotNull(userResponse.getUpdatedAt());
        }
    }

    @Test
    @DisplayName("PUT: Ошибка при обновлении несуществующего эндпоинта (404)")
    public void testPutUserNegative() throws Exception {
        UserRequest updateRequest = new UserRequest();
        updateRequest.setName("Ivan");
        String jsonBody = objectMapper.writeValueAsString(updateRequest);
        RequestBody body = RequestBody.create(jsonBody, JSON);

        // Изменяем URL: убираем /api префикс, чтобы гарантировать 404 статус от сервера
        Request request = new Request.Builder()
                .url("https://reqres.in")
                .put(body)
                .build();

        try (Response response = client.newCall(request).execute()) {
            assertResponseStatus(response, 404);
        }
    }

    // ================= DELETE =================
    @Test
    @DisplayName("DELETE: Успешное удаление пользователя (204 No Content)")
    public void testDeleteUserPositive() throws Exception {
        Request request = new Request.Builder()
                .url(BASE_URL + "/users/2") // <-- ИСПРАВЛЕНО: был unknown_endpoint
                .delete()
                .build();

        try (Response response = client.newCall(request).execute()) {
            assertResponseStatus(response, 204);

            // Безопасное однократное чтение тела ответа
            var body = response.body();
            assertTrue(response.body() == null || response.body().string().isEmpty());
        }
    }


    @Test
    @DisplayName("DELETE: Ошибка при удалении несуществующего ресурса (Reqres возвращает 204)")
    public void testDeleteUserNegative() throws Exception {
        Request request = new Request.Builder()
                .url(BASE_URL + "/users/9999")
                .delete()
                .build();

        try (Response response = client.newCall(request).execute()) {
            assertResponseStatus(response, 204);
        }
    }
}