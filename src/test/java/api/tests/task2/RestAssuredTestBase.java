package api.tests.task2;

import io.restassured.RestAssured;
import org.junit.jupiter.api.BeforeEach;

public class RestAssuredTestBase {

    @BeforeEach
    public void setUp() {
        // Устанавливаем базовый URI для всех запросов в этом классе
        RestAssured.baseURI = "https://reqres.in/api";

        // Включаем логирование запросов и ответов только при падении теста (очень полезно для отладки)
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();


    }
}