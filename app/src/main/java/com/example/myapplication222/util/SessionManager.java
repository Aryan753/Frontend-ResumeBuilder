package com.example.myapplication222.util;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {
    private static final String PREF_NAME = "resume_builder_prefs";
    private static final String KEY_ACCESS_TOKEN   = "access_token";
    private static final String KEY_REFRESH_TOKEN  = "refresh_token";
    private static final String KEY_USER_ID        = "user_id";
    private static final String KEY_USER_NAME      = "user_name";
    private static final String KEY_USER_EMAIL     = "user_email";
    private static final String KEY_USER_PHONE     = "user_phone";
    private static final String KEY_USER_PICTURE   = "user_picture";
    private static final String KEY_FREE_REMAINING = "free_remaining";
    private static final String KEY_AD_CREDITS     = "ad_credits";
    private static final String KEY_IS_LOGGED_IN   = "is_logged_in";
    private static final String KEY_IS_ADMIN       = "is_admin";

    private final SharedPreferences prefs;
    private final SharedPreferences.Editor editor;

    public SessionManager(Context ctx) {
        prefs  = ctx.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = prefs.edit();
    }

    public void saveSession(String accessToken, String refreshToken,
                            String userId, String name, String email,
                            String phone, String picture, int freeRemaining, boolean isAdmin) {
        editor.putString (KEY_ACCESS_TOKEN,   accessToken);
        editor.putString (KEY_REFRESH_TOKEN,  refreshToken);
        editor.putString   (KEY_USER_ID,        userId);
        editor.putString (KEY_USER_NAME,      name);
        editor.putString (KEY_USER_EMAIL,     email);
        editor.putString (KEY_USER_PHONE,     phone   != null ? phone   : "");
        editor.putString (KEY_USER_PICTURE,   picture != null ? picture : "");
        editor.putInt    (KEY_FREE_REMAINING, freeRemaining);
        editor.putBoolean(KEY_IS_LOGGED_IN,   true);
        editor.putBoolean(KEY_IS_ADMIN,       isAdmin);
        editor.apply();
    }

    // Backward-compat overload (non-admin)
    public void saveSession(String at, String rt, String id, String name,
                            String email, String phone, String pic, int free) {
        saveSession(at, rt, id, name, email, phone, pic, free, false);
    }

    public void updateFreeRemaining(int remaining)    { editor.putInt(KEY_FREE_REMAINING, remaining).apply(); }
    public void updateAdCredits(int credits)           { editor.putInt(KEY_AD_CREDITS, credits).apply(); }
    public void updateProfile(String name, String ph)  {
        editor.putString(KEY_USER_NAME, name).putString(KEY_USER_PHONE, ph != null ? ph : "").apply();
    }

    public boolean isLoggedIn()       { return prefs.getBoolean(KEY_IS_LOGGED_IN, false); }
    public boolean isAdmin()          { return prefs.getBoolean(KEY_IS_ADMIN,     false); }
    public String  getAccessToken()   { return prefs.getString(KEY_ACCESS_TOKEN,   null); }
    public String  getRefreshToken()  { return prefs.getString(KEY_REFRESH_TOKEN,  null); }
    public String   getUserId()        { return prefs.getString  (KEY_USER_ID,        null);   }
    public String  getUserName()      { return prefs.getString(KEY_USER_NAME,      "");   }
    public String  getUserEmail()     { return prefs.getString(KEY_USER_EMAIL,     "");   }
    public String  getUserPhone()     { return prefs.getString(KEY_USER_PHONE,     "");   }
    public String  getUserPicture()   { return prefs.getString(KEY_USER_PICTURE,   "");   }
    public int     getFreeRemaining() { return prefs.getInt   (KEY_FREE_REMAINING,  2);   }
    public int     getAdCredits()     { return prefs.getInt   (KEY_AD_CREDITS,      0);   }

    public void clearSession() { editor.clear().apply(); }
    public void updateTokens(String accessToken, String refreshToken) {
        // Shared preferences mein save karo
        editor.putString(KEY_ACCESS_TOKEN, accessToken);
        editor.putString(KEY_REFRESH_TOKEN, refreshToken);
        editor.apply();
    }

}
