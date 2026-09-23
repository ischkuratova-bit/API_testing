package api.tests.task1;

import okhttp3.OkHttpClient;
import okhttp3.Response;
import org.junit.jupiter.api.BeforeEach;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class TestBase {
    protected OkHttpClient client;
    protected static final String BASE_URL = "https://reqres.in/api";

    @BeforeEach
    public void setUp() throws InterruptedException {
        // Инициализация клиента ОКНТТР перед каждым тестом
        client = new OkHttpClient();

        //  Пауза 1.5 секунды, чтобы избежать ошибки 429 от Cloudflare
        Thread.sleep(1500);
    }
    // Универсальный метод проверки HTTP-статуса ответа

    protected void assertResponseStatus(Response response, int expectedStatusCode) {
        assertEquals(expectedStatusCode,response.code(),
                "Ожидался статус код" + expectedStatusCode + ", но получен " + response.code());
    }
}
