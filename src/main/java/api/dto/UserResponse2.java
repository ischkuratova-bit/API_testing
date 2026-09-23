package api.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record UserResponse2(
        Integer id,
        String name,
        String job,
        @JsonProperty("createdAt") String createdAt,
        @JsonProperty("updatedAt") String updatedAt,
        Integer page,
        @JsonProperty("per_page") Integer perPage,
        Integer total,
        @JsonProperty("total_pages") Integer totalPages,
        List<UserData> data
) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record UserData(
            Integer id,
            String email,
            @JsonProperty("first_name") String firstName,
            @JsonProperty("last_name") String lastName,
            String avatar
    ) {}
}
