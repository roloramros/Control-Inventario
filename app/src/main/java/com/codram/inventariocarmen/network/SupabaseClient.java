package com.codram.inventariocarmen.network;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;

import com.codram.inventariocarmen.BuildConfig;

import java.io.IOException;

import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class SupabaseClient {
    private static final String PREFS_NAME = "secure_prefs";
    private static final String JWT_KEY = "jwt_token";
    private static SupabaseClient instance;
    private final Retrofit authClient;
    private final Retrofit restClient;
    private final SharedPreferences sharedPreferences;

    private SupabaseClient(Context context) {
        try {
            MasterKey masterKey = new MasterKey.Builder(context)
                    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                    .build();

            sharedPreferences = EncryptedSharedPreferences.create(
                    context,
                    PREFS_NAME,
                    masterKey,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            );
        } catch (Exception e) {
            throw new RuntimeException("Error initializing EncryptedSharedPreferences", e);
        }

        HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor();
        loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);

        // Auth Interceptor
        Interceptor authInterceptor = chain -> {
            Request original = chain.request();
            Request request = original.newBuilder()
                    .header("apikey", BuildConfig.SUPABASE_KEY)
                    .build();
            return chain.proceed(request);
        };

        OkHttpClient authOkHttp = new OkHttpClient.Builder()
                .addInterceptor(authInterceptor)
                .addInterceptor(loggingInterceptor)
                .build();

        authClient = new Retrofit.Builder()
                .baseUrl(BuildConfig.SUPABASE_URL + "/auth/v1/")
                .client(authOkHttp)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        // Rest Interceptor
        Interceptor restInterceptor = chain -> {
            Request original = chain.request();
            Request.Builder builder = original.newBuilder()
                    .header("apikey", BuildConfig.SUPABASE_KEY)
                    .header("Prefer", "return=representation")
                    .header("Content-Type", "application/json");

            String token = getToken();
            if (token != null && !token.isEmpty()) {
                builder.header("Authorization", "Bearer " + token);
            }

            return chain.proceed(builder.build());
        };

        OkHttpClient restOkHttp = new OkHttpClient.Builder()
                .addInterceptor(restInterceptor)
                .addInterceptor(loggingInterceptor)
                .build();

        restClient = new Retrofit.Builder()
                .baseUrl(BuildConfig.SUPABASE_URL + "/rest/v1/")
                .client(restOkHttp)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
    }

    public static synchronized SupabaseClient getInstance(Context context) {
        if (instance == null) {
            instance = new SupabaseClient(context.getApplicationContext());
        }
        return instance;
    }

    public Retrofit getAuthClient() {
        return authClient;
    }

    public Retrofit getRestClient() {
        return restClient;
    }

    public void saveToken(String token) {
        sharedPreferences.edit().putString(JWT_KEY, token).apply();
    }

    public String getToken() {
        return sharedPreferences.getString(JWT_KEY, null);
    }

    public void clearToken() {
        sharedPreferences.edit().remove(JWT_KEY).apply();
    }
}
