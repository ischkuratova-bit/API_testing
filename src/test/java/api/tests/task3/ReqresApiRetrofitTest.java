package api.tests.task3;

import api.dto.UserRequest;
import api.dto.UserResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import retrofit2.Response;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

public class ReqresApiRetrofitTest extends RetrofitTestBase{
    @Test
    @DisplayName("GET: Успешное получение списка пользователей (страница 2)")
    public void testGetUsersPositive() throws IOException {
        Response<UserResponse> response = apiService.getUsers(2).execute();

        assertTrue(response.isSuccessful());
        assertEquals(200, response.code());
        assertNotNull(response.body());
        assertEquals(2, response.body().getPage());
        assertFalse(response.body().getData().isEmpty());
    }

    @Test
    @DisplayName("GET: Ошибка при запросе несуществующего пользователя по ID (404)")
    public void testGetUserNegative() throws IOException {
        // ИЗМЕНЕНО: Вместо абстрактного неизвестного пути тестируем конкретный несуществующий ID
        Response<UserResponse> response = apiService.getUserById(9999).execute();

        assertFalse(response.isSuccessful());
        assertEquals(404, response.code());
    }

    @Test
    @DisplayName("POST: Успешное создание пользователя")
    public void testPostUserPositive() throws IOException {
        UserRequest request = new UserRequest("Maxim", "QA Engineer");
        Response<UserResponse> response = apiService.createUser(request).execute();

        assertTrue(response.isSuccessful());
        assertEquals(201, response.code());
        assertEquals("Maxim", response.body().getName());
        assertEquals("QA Engineer", response.body().getJob());
        assertNotNull(response.body().getCreatedAt());
    }

    @Test
    @DisplayName("POST: Проверка поведения API при отправке пустых полей (null)")
    public void testPostUserNegative() throws IOException {
        // ИЗМЕНЕНО: Вместо синтаксически невалидного JSON отправляем валидный, но пустой объект.
        // Это проверяет, как API и Gson обрабатывают null-значения.
        UserRequest emptyRequest = new UserRequest(null, null);
        Response<UserResponse> response = apiService.createUser(emptyRequest).execute();

        // Reqres.in вернет 201, но поля будут null. Мы проверяем именно это поведение.
        assertTrue(response.isSuccessful());
        assertNull(response.body().getName(), "Имя должно быть null");
        assertNull(response.body().getJob(), "Должность должна быть null");
    }

    @Test
    @DisplayName("PUT: Успешное обновление данных пользователя")
    public void testPutUserPositive() throws IOException {
        UserRequest request = new UserRequest("Ivan", "Senior Automation QA");
        Response<UserResponse> response = apiService.updateUser(2, request).execute();

        assertTrue(response.isSuccessful());
        assertEquals(200, response.code());
        assertEquals("Ivan", response.body().getName());
        assertEquals("Senior Automation QA", response.body().getJob());
        assertNotNull(response.body().getUpdatedAt());
    }

    @Test
    @DisplayName("DELETE: Успешное удаление пользователя (204 No Content)")
    public void testDeleteUserPositive() throws IOException {
        Response<Void> response = apiService.deleteUser(2).execute();

        assertTrue(response.isSuccessful());
        assertEquals(204, response.code());
        assertNull(response.body());
    }
}
