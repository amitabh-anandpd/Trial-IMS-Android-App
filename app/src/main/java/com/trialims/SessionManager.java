package com.trialims;

import android.content.Context;
import android.content.SharedPreferences;

import com.trialims.models.User;

public class SessionManager {

    private static final String PREFS_AUTH = "ims_auth";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
    private static final String KEY_ACCESS_TOKEN = "access_token";
    private static final String KEY_REFRESH_TOKEN = "refresh_token";
    private static final String KEY_ROLE = "role";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_AUTH_MODE = "auth_mode";

    private static final String AUTH_MODE_JWT = "jwt";
    private static final String AUTH_MODE_SESSION = "session";

    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREFS_AUTH, Context.MODE_PRIVATE);
    }

    public void saveSession(long userId, String accessToken, String refreshToken, String role, String email,
                            String username) {
        prefs.edit()
                .putBoolean(KEY_IS_LOGGED_IN, true)
                .putLong(KEY_USER_ID, userId)
                .putString(KEY_ACCESS_TOKEN, safeValue(accessToken))
                .putString(KEY_REFRESH_TOKEN, safeValue(refreshToken))
                .putString(KEY_ROLE, safeValue(role))
                .putString(KEY_EMAIL, safeValue(email))
                .putString(KEY_USERNAME, safeValue(username))
                .putString(KEY_AUTH_MODE,
                    safeValue(accessToken).isEmpty() ? AUTH_MODE_SESSION : AUTH_MODE_JWT)
                .apply();
    }

    public void clearSession() {
        prefs.edit().clear().apply();
    }

    public boolean isLoggedIn() {
        if (!prefs.getBoolean(KEY_IS_LOGGED_IN, false)) {
            return false;
        }

        if (isSessionAuthMode()) {
            return true;
        }

        String token = getAccessToken();
        return token != null && !token.trim().isEmpty();
    }

    public boolean isSessionAuthMode() {
        String mode = prefs.getString(KEY_AUTH_MODE, AUTH_MODE_JWT);
        return AUTH_MODE_SESSION.equalsIgnoreCase(mode);
    }

    public long getUserId() {
        return prefs.getLong(KEY_USER_ID, -1L);
    }

    public String getAccessToken() {
        return prefs.getString(KEY_ACCESS_TOKEN, "");
    }

    public String getRefreshToken() {
        return prefs.getString(KEY_REFRESH_TOKEN, "");
    }

    public String getRole() {
        return prefs.getString(KEY_ROLE, User.ROLE_STUDENT);
    }

    public String getEmail() {
        return prefs.getString(KEY_EMAIL, "");
    }

    public String getUsername() {
        return prefs.getString(KEY_USERNAME, "");
    }

    public void setAccessToken(String accessToken) {
        prefs.edit().putString(KEY_ACCESS_TOKEN, safeValue(accessToken)).apply();
    }

    public void setRefreshToken(String refreshToken) {
        prefs.edit().putString(KEY_REFRESH_TOKEN, safeValue(refreshToken)).apply();
    }

    public void updateTokens(String accessToken, String refreshToken) {
        SharedPreferences.Editor editor = prefs.edit().putString(KEY_ACCESS_TOKEN, safeValue(accessToken));
        if (refreshToken != null && !refreshToken.trim().isEmpty()) {
            editor.putString(KEY_REFRESH_TOKEN, refreshToken.trim());
        }
        editor.apply();
    }

    private String safeValue(String value) {
        return value == null ? "" : value.trim();
    }
}
