package api.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)


public class UserResponse {
    private Integer id;
    public String name;
    private String job;

    // Явный маппинг для Gson (Retrofit) и Jackson (OkHttp) lkz 3-его задания
    @SerializedName("createdAt")
    @JsonProperty("createdAt")
    private String createdAt;

    @SerializedName("updatedAt")
    @JsonProperty("updatedAt")
    private String updatedAt;

    // поля для GET / users
    public Integer page;

    @SerializedName("per_page")
    @JsonProperty("per_page")
    private Integer per_page;

    private Integer total;

    @SerializedName("total_pages")
    @JsonProperty("total_pages")
    private Integer total_pages;

    private java.util.List<UserData> data;

    public String name() {
        return "";
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class UserData {
        private Integer id;
        private String email;

        @SerializedName("first_name")
        @JsonProperty("first_name")
        private String first_name;

        @SerializedName("last_name")
        @JsonProperty("last_name")
        private String last_name;

        private String avatar;
    }
}

