package tn.isim.echeance.util;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

/** Reglages memorises (SharedPreferences) : theme sombre et mode de tri. */
public class PrefsManager {

    public static final String SORT_URGENCE = "urgence";
    public static final String SORT_TITRE = "titre";

    private static final String FILE = "echeance_prefs";
    private static final String KEY_DARK = "dark_mode";
    private static final String KEY_SORT = "sort_mode";

    private final SharedPreferences prefs;

    public PrefsManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    public boolean isDarkMode() {
        return prefs.getBoolean(KEY_DARK, false);
    }

    public void setDarkMode(boolean dark) {
        prefs.edit().putBoolean(KEY_DARK, dark).apply();
    }

    public String getSortMode() {
        return prefs.getString(KEY_SORT, SORT_URGENCE);
    }

    public void setSortMode(String mode) {
        prefs.edit().putString(KEY_SORT, mode).apply();
    }

    /** Applique le theme memorise a toute l'application (appele aussi au demarrage). */
    public void applyTheme() {
        AppCompatDelegate.setDefaultNightMode(
                isDarkMode() ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
    }
}
