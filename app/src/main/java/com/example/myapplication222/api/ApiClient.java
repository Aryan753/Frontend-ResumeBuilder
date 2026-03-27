package com.example.myapplication222.api;

import android.content.Context;
import android.util.Log;

import com.example.myapplication222.BuildConfig;
import com.example.myapplication222.model.ApiResponse;
import com.example.myapplication222.model.AuthResponse;
import com.example.myapplication222.util.SessionManager;

import java.util.concurrent.TimeUnit;

import okhttp3.Authenticator;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.Route;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;


public class ApiClient {

    private static Retrofit retrofit;
    private static ApiService apiService;

    public static synchronized ApiService getApiService(Context context) {
        if (apiService == null) {
            apiService = getRetrofit(context).create(ApiService.class);
        }
        return apiService;
    }

    private static synchronized Retrofit getRetrofit(Context context) {
        if (retrofit == null) {
            SessionManager sessionManager = new SessionManager(context.getApplicationContext());

            HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor();
            loggingInterceptor.setLevel(BuildConfig.DEBUG ?
                    HttpLoggingInterceptor.Level.BODY : HttpLoggingInterceptor.Level.NONE);

            // ── Auto refresh on 401 ──
            Authenticator authenticator = (Route route, Response response) -> {

                // 2 baar se zyada retry mat karo
                if (responseCount(response) >= 2) return null;

                String refreshToken = sessionManager.getRefreshToken();
                if (refreshToken == null || refreshToken.isEmpty()) return null;

                try {
                    // Synchronous call — background thread pe hoga automatically
                    retrofit2.Response<ApiResponse<AuthResponse>> refreshResponse =
                            new Retrofit.Builder()
                                    .baseUrl(BuildConfig.BASE_URL)
                                    .addConverterFactory(GsonConverterFactory.create())
                                    .build()
                                    .create(ApiService.class)
                                    .refreshToken("Bearer " + refreshToken)
                                    .execute();

                    if (refreshResponse.isSuccessful()
                            && refreshResponse.body() != null
                            && refreshResponse.body().isSuccess()) {

                        AuthResponse auth = refreshResponse.body().getData();

                        // Naye tokens save karo
                        sessionManager.updateTokens(
                                auth.getAccessToken(),
                                auth.getRefreshToken()
                        );

                        // Original request naye token ke saath retry karo
                        return response.request().newBuilder()
                                .header("Authorization", "Bearer " + auth.getAccessToken())
                                .build();
                    }

                } catch (Exception e) {
                    e.printStackTrace();
                }

                return null;
            };

            OkHttpClient client = new OkHttpClient.Builder()
                    .connectTimeout(60, TimeUnit.SECONDS)
                    .readTimeout(120, TimeUnit.SECONDS)
                    .writeTimeout(120, TimeUnit.SECONDS)
                    .addInterceptor(chain -> {
                        Request original = chain.request();
                        String token = sessionManager.getAccessToken();
                        if (token != null && !token.isEmpty()) {
                            Request req = original.newBuilder()
                                    .header("Authorization", "Bearer " + token)
                                    .method(original.method(), original.body())
                                    .build();
                            return chain.proceed(req);
                        }
                        return chain.proceed(original);
                    })
                    .authenticator(authenticator)   // ← yeh add hua
                    .addInterceptor(loggingInterceptor)
                    .build();

            retrofit = new Retrofit.Builder()
                    .baseUrl(BuildConfig.BASE_URL)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit;
    }

    // Retry count check
    private static int responseCount(Response response) {
        int result = 1;
        while ((response = response.priorResponse()) != null) {
            result++;
        }
        return result;
    }

    public static synchronized void reset() {
        retrofit = null;
        apiService = null;
    }
}