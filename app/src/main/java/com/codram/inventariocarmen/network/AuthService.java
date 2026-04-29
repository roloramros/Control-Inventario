package com.codram.inventariocarmen.network;

import com.codram.inventariocarmen.model.AuthResponse;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;
import java.util.Map;

public interface AuthService {
    @POST("token?grant_type=password")
    Call<AuthResponse> login(@Body Map<String, String> credentials);
}
