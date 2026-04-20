package com.trialims;

import android.app.Application;

import com.trialims.api.ApiClient;
import com.trialims.api.ApiService;

public class App extends Application {

    private ApiService apiService;

    @Override
    public void onCreate() {
        super.onCreate();
        ApiClient.init();
        apiService = ApiClient.getApiService();
    }

    public ApiService getApiService() {
        return apiService;
    }

    public void updateBaseUrl(String baseUrl) {
        ApiClient.rebuild(baseUrl);
        apiService = ApiClient.getApiService();
    }
}
