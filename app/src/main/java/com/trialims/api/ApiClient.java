package com.trialims.api;

import com.trialims.BuildConfig;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public final class ApiClient {

    private static Retrofit retrofit;
    private static ApiService apiService;

    private ApiClient() {
    }

    public static synchronized void init() {
        init(BuildConfig.API_BASE_URL);
    }

    public static synchronized void init(String baseUrl) {
        String normalizedUrl = normalizeBaseUrl(baseUrl);

        retrofit = new Retrofit.Builder()
                .baseUrl(normalizedUrl)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        apiService = retrofit.create(ApiService.class);
    }

    public static synchronized void rebuild(String baseUrl) {
        init(baseUrl);
    }

    public static synchronized ApiService getApiService() {
        if (apiService == null) {
            init();
        }
        return apiService;
    }

    public static synchronized Retrofit getRetrofit() {
        if (retrofit == null) {
            init();
        }
        return retrofit;
    }

    private static String normalizeBaseUrl(String baseUrl) {
        if (baseUrl == null || baseUrl.trim().isEmpty()) {
            return BuildConfig.API_BASE_URL;
        }
        String value = baseUrl.trim();
        return value.endsWith("/") ? value : value + "/";
    }
}