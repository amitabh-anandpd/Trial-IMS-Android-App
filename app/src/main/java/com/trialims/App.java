package com.trialims;

import android.app.Application;

import com.trialims.api.ApiClient;
import com.trialims.api.ApiService;

public class App extends Application {

    private ApiService apiService;
    private SessionManager sessionManager;

    @Override
    public void onCreate() {
        super.onCreate();
        sessionManager = new SessionManager(getApplicationContext());
        ApiClient.init(getApplicationContext());
        apiService = ApiClient.getApiService();
    }

    public ApiService getApiService() {
        return apiService;
    }

    public SessionManager getSessionManager() {
        return sessionManager;
    }

    public void updateBaseUrl(String baseUrl) {
        ApiClient.rebuild(baseUrl);
        apiService = ApiClient.getApiService();
    }
}
