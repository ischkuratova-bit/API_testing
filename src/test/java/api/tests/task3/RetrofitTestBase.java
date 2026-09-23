package api.tests.task3;

import com.google.gson.FieldNamingPolicy;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.junit.jupiter.api.BeforeEach;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitTestBase {

    protected ReqresApiService apiService;

    @BeforeEach
    public void setUp() throws InterruptedException {
        // Задержка 1.5 секунды, чтобы избежать блокировок 429 от Cloudflare
        Thread.sleep(1500);
        // Настройка Gson для автоматического маппинга camelCase <-> snake_case.
        // Это позволяет использовать DTO из Задания 1 без изменения их кода.
        Gson gson = new GsonBuilder()
                .setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
                .create();

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://reqres.in/api/")
                .addConverterFactory(GsonConverterFactory.create(gson))
                .build();

        apiService = retrofit.create(ReqresApiService.class);
    }
}
