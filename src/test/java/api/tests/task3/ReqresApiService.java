package api.tests.task3;

import api.dto.UserRequest;
import api.dto.UserResponse;
import retrofit2.Call;
import retrofit2.http.*;

public interface ReqresApiService {
    @GET("users")
    Call<UserResponse> getUsers(@Query("page") int page);

    @GET("users/{id}")
    Call<UserResponse> getUserById(@Path("id") int id);

    @POST("users")
    Call<UserResponse> createUser(@Body UserRequest request);

    @PUT("users/{id}")
    Call<UserResponse> updateUser(@Path("id") int id, @Body UserRequest request);

    @DELETE("users/{id}")
    Call<Void> deleteUser(@Path("id") int id);
}
