package api.tests.task2;

 //Эксперимент с ИИ (ai-assisted-solution)
//Промпт для ИИ: "Преобразуй этот Java-класс с @Data в Java-запись:
// [код класса UserResponse с полями first_name, last_name и т.д.]"
// ответ ИИ:

import lombok.Data; // ОШИБКА 1: Lombok не нужен и не работает с records так же
import java.util.List;

//@Data // ОШИБКА 2: Аннотация Lombok для записей избыточна и может вызвать конфликты
public record UResponse_ИИ(
        Integer id,
        String name,
        String job,
        String createdAt,
        String updatedAt,
        Integer page,
        Integer per_page, // ОШИБКА 3: Нарушен Java Naming Convention (camelCase)
        Integer total,
        Integer total_pages, // ОШИБКА 3
        List<UserData> data
) {
    public record UserData(Integer id, String email, String first_name, String last_name, String avatar) {}
}
