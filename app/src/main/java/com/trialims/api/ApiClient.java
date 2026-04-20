package com.trialims.api;

import android.content.Context;
import android.content.SharedPreferences;

import com.trialims.BuildConfig;
import com.trialims.SessionManager;

import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

import okhttp3.Authenticator;
import okhttp3.Cookie;
import okhttp3.CookieJar;
import okhttp3.HttpUrl;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.ResponseBody;
import okhttp3.Route;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public final class ApiClient {

    private static final String TOKEN_REFRESH_PATH = "/api/auth/token/refresh/";

    private static Retrofit retrofit;
    private static ApiService apiService;
    private static SessionManager sessionManager;
    private static String currentBaseUrl;
    private static SessionCookieJar sessionCookieJar;

    private ApiClient() {
    }

    public static synchronized void init(Context context) {
        init(context, BuildConfig.API_BASE_URL);
    }

    public static synchronized void init(Context context, String baseUrl) {
        if (context == null) {
            throw new IllegalArgumentException("Context cannot be null");
        }

        sessionManager = new SessionManager(context.getApplicationContext());
        if (sessionCookieJar == null) {
            sessionCookieJar = new SessionCookieJar(context.getApplicationContext());
        }
        initInternal(baseUrl);
    }

    @Deprecated
    public static synchronized void init() {
        initInternal(BuildConfig.API_BASE_URL);
    }

    @Deprecated
    public static synchronized void init(String baseUrl) {
        initInternal(baseUrl);
    }

    private static synchronized void initInternal(String baseUrl) {
        String normalizedUrl = normalizeBaseUrl(baseUrl);
        currentBaseUrl = normalizedUrl;

        OkHttpClient client = new OkHttpClient.Builder()
                .cookieJar(sessionCookieJar == null ? CookieJar.NO_COOKIES : sessionCookieJar)
                .addInterceptor(chain -> {
                    Request originalRequest = chain.request();
                    Request.Builder requestBuilder = originalRequest.newBuilder();

                    if (sessionManager != null && !shouldSkipAuthForPath(originalRequest.url().encodedPath())) {
                        String accessToken = sessionManager.getAccessToken();
                        if (accessToken != null && !accessToken.trim().isEmpty()) {
                            requestBuilder.header("Authorization", "Bearer " + accessToken);
                        }
                    }

                    if (sessionCookieJar != null && isUnsafeMethod(originalRequest.method())) {
                        String csrfToken = sessionCookieJar.findCookieValue(originalRequest.url(), "csrftoken");
                        if ((csrfToken == null || csrfToken.trim().isEmpty())
                                && sessionManager != null
                                && sessionManager.isSessionAuthMode()) {
                            ensureCsrfCookie(originalRequest.url());
                            csrfToken = sessionCookieJar.findCookieValue(originalRequest.url(), "csrftoken");
                        }

                        if (csrfToken != null && !csrfToken.trim().isEmpty()) {
                            requestBuilder.header("X-CSRFToken", csrfToken);
                            requestBuilder.header("Referer", buildReferer(originalRequest.url()));
                        }
                    }

                    return chain.proceed(requestBuilder.build());
                })
                .authenticator(new TokenRefreshAuthenticator())
                .build();

        retrofit = new Retrofit.Builder()
                .baseUrl(normalizedUrl)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        apiService = retrofit.create(ApiService.class);
    }

    public static synchronized void rebuild(String baseUrl) {
        initInternal(baseUrl);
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

    public static synchronized void clearCookies() {
        if (sessionCookieJar != null) {
            sessionCookieJar.clear();
        }
    }

    private static String normalizeBaseUrl(String baseUrl) {
        if (baseUrl == null || baseUrl.trim().isEmpty()) {
            return BuildConfig.API_BASE_URL;
        }
        String value = baseUrl.trim();
        return value.endsWith("/") ? value : value + "/";
    }

    private static boolean shouldSkipAuthForPath(String path) {
        if (path == null) {
            return false;
        }
        return path.contains("/api/accounts/login/")
                || path.contains("/api/accounts/signup/")
                || path.contains("/api/auth/token/")
            || path.contains("/api/token/")
                || path.contains(TOKEN_REFRESH_PATH);
    }

    private static int responseCount(Response response) {
        int result = 1;
        while ((response = response.priorResponse()) != null) {
            result++;
        }
        return result;
    }

    private static boolean isUnsafeMethod(String method) {
        if (method == null) {
            return false;
        }
        return "POST".equalsIgnoreCase(method)
                || "PUT".equalsIgnoreCase(method)
                || "PATCH".equalsIgnoreCase(method)
                || "DELETE".equalsIgnoreCase(method);
    }

    private static String buildReferer(HttpUrl url) {
        if (url == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        sb.append(url.scheme()).append("://").append(url.host());
        if (url.port() != HttpUrl.defaultPort(url.scheme())) {
            sb.append(":").append(url.port());
        }
        sb.append("/");
        return sb.toString();
    }

    private static synchronized void ensureCsrfCookie(HttpUrl targetUrl) {
        if (sessionCookieJar == null || targetUrl == null) {
            return;
        }

        String existing = sessionCookieJar.findCookieValue(targetUrl, "csrftoken");
        if (existing != null && !existing.trim().isEmpty()) {
            return;
        }

        OkHttpClient client = new OkHttpClient.Builder()
                .cookieJar(sessionCookieJar)
                .build();

        String[] candidatePaths = new String[] {
                "api/accounts/login/",
                "admin/login/",
                "api/accounts/users/"
        };

        for (String path : candidatePaths) {
            try {
                HttpUrl url = targetUrl.newBuilder()
                        .encodedPath("/" + path)
                        .query(null)
                        .build();

                Request request = new Request.Builder()
                        .url(url)
                        .get()
                        .build();

                Response response = client.newCall(request).execute();
                closeQuietly(response.body());

                String refreshed = sessionCookieJar.findCookieValue(targetUrl, "csrftoken");
                if (refreshed != null && !refreshed.trim().isEmpty()) {
                    return;
                }
            } catch (Exception ignored) {
                // Try next candidate path.
            }
        }
    }

    private static synchronized String refreshAccessToken() {
        if (sessionManager == null) {
            return null;
        }

        String refreshToken = sessionManager.getRefreshToken();
        if (refreshToken == null || refreshToken.trim().isEmpty()) {
            return null;
        }

        OkHttpClient refreshClient = new OkHttpClient.Builder().build();
        String primaryRefreshUrl = currentBaseUrl + "api/auth/token/refresh/";
        String fallbackRefreshUrl = currentBaseUrl + "api/token/refresh/";

        try {
            JSONObject bodyJson = new JSONObject();
            bodyJson.put("refresh", refreshToken);

            RequestBody requestBody = RequestBody.create(
                    bodyJson.toString(),
                    MediaType.parse("application/json; charset=utf-8")
            );

            String payload = executeRefreshRequest(refreshClient, primaryRefreshUrl, requestBody);
            if (payload == null) {
                payload = executeRefreshRequest(refreshClient, fallbackRefreshUrl, requestBody);
            }
            if (payload == null) {
                return null;
            }

            JSONObject json = new JSONObject(payload);
            String newAccess = json.optString("access", "");
            String newRefresh = json.optString("refresh", refreshToken);

            if (newAccess.trim().isEmpty()) {
                return null;
            }

            sessionManager.updateTokens(newAccess, newRefresh);
            return newAccess;
        } catch (Exception ignored) {
            return null;
        }
    }

    private static String executeRefreshRequest(OkHttpClient client, String url, RequestBody requestBody)
            throws IOException {
        Request request = new Request.Builder()
                .url(url)
                .post(requestBody)
                .build();

        Response response = client.newCall(request).execute();
        if (!response.isSuccessful()) {
            closeQuietly(response.body());
            return null;
        }

        ResponseBody body = response.body();
        if (body == null) {
            return null;
        }

        return body.string();
    }

    private static void closeQuietly(ResponseBody body) {
        if (body == null) {
            return;
        }
        try {
            body.close();
        } catch (Exception ignored) {
        }
    }

    private static class TokenRefreshAuthenticator implements Authenticator {
        @Override
        public Request authenticate(Route route, Response response) throws IOException {
            if (responseCount(response) >= 2) {
                return null;
            }

            String path = response.request().url().encodedPath();
            if (shouldSkipAuthForPath(path)) {
                return null;
            }

            if (sessionManager == null) {
                return null;
            }

            synchronized (ApiClient.class) {
                String currentAccess = sessionManager.getAccessToken();
                String currentHeader = response.request().header("Authorization");

                if (currentAccess != null && !currentAccess.isEmpty()) {
                    String latestHeader = "Bearer " + currentAccess;
                    if (!latestHeader.equals(currentHeader)) {
                        return response.request().newBuilder()
                                .header("Authorization", latestHeader)
                                .build();
                    }
                }

                String refreshedAccess = refreshAccessToken();
                if (refreshedAccess == null || refreshedAccess.trim().isEmpty()) {
                    sessionManager.clearSession();
                    return null;
                }

                return response.request().newBuilder()
                        .header("Authorization", "Bearer " + refreshedAccess)
                        .build();
            }
        }
    }

    private static class SessionCookieJar implements CookieJar {
        private static final String PREFS_COOKIES = "ims_cookie_store";
        private static final String KEY_COOKIES = "cookies";

        private final List<Cookie> cookies = new ArrayList<>();
        private final SharedPreferences prefs;

        SessionCookieJar(Context context) {
            prefs = context.getSharedPreferences(PREFS_COOKIES, Context.MODE_PRIVATE);
        }

        @Override
        public synchronized void saveFromResponse(HttpUrl url, List<Cookie> newCookies) {
            for (Cookie newCookie : newCookies) {
                Iterator<Cookie> iterator = cookies.iterator();
                while (iterator.hasNext()) {
                    Cookie existing = iterator.next();
                    if (sameCookie(existing, newCookie)) {
                        iterator.remove();
                    }
                }
                cookies.add(newCookie);
            }
            persistCookies();
        }

        @Override
        public synchronized List<Cookie> loadForRequest(HttpUrl url) {
            restoreCookies(url);

            List<Cookie> validCookies = new ArrayList<>();
            long now = System.currentTimeMillis();
            Iterator<Cookie> iterator = cookies.iterator();
            while (iterator.hasNext()) {
                Cookie cookie = iterator.next();
                if (cookie.expiresAt() < now) {
                    iterator.remove();
                    continue;
                }
                if (cookie.matches(url)) {
                    validCookies.add(cookie);
                }
            }
            persistCookies();
            return validCookies;
        }

        public synchronized void clear() {
            cookies.clear();
            prefs.edit().remove(KEY_COOKIES).apply();
        }

        private boolean sameCookie(Cookie a, Cookie b) {
            return a.name().equals(b.name())
                    && a.domain().equals(b.domain())
                    && a.path().equals(b.path());
        }

        private void persistCookies() {
            Set<String> serialized = new HashSet<>();
            for (Cookie cookie : cookies) {
                serialized.add(cookie.toString());
            }
            prefs.edit().putStringSet(KEY_COOKIES, serialized).apply();
        }

        private void restoreCookies(HttpUrl url) {
            if (!cookies.isEmpty()) {
                return;
            }

            Set<String> serialized = prefs.getStringSet(KEY_COOKIES, Collections.emptySet());
            if (serialized == null || serialized.isEmpty()) {
                return;
            }

            for (String rawCookie : serialized) {
                Cookie parsed = Cookie.parse(url, rawCookie);
                if (parsed != null) {
                    cookies.add(parsed);
                }
            }
        }

        synchronized String findCookieValue(HttpUrl url, String cookieName) {
            if (cookieName == null || cookieName.trim().isEmpty()) {
                return null;
            }

            restoreCookies(url);
            long now = System.currentTimeMillis();
            for (Cookie cookie : cookies) {
                if (cookie.expiresAt() < now) {
                    continue;
                }
                if (cookieName.equals(cookie.name()) && cookie.matches(url)) {
                    return cookie.value();
                }
            }
            return null;
        }
    }
}