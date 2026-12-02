package com.liskovsoft.smartyoutubetv2.common.prefs;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Categories of the Movies section.<br/>
 * Stored as lines: enabled flag (1/0) followed by the category name.
 */
public class MovieData {
    private static final String PREFS_NAME = "movie_data";
    private static final String KEY_CATEGORIES = "categories";
    private static final String KEY_SECTION_ADDED = "section_added";
    private static final String[] DEFAULT_CATEGORIES = {"Animasyon", "Aksiyon", "Fantastik", "Bilim Kurgu", "Korku"};
    private static MovieData sInstance;
    private final SharedPreferences mPrefs;
    private final Map<String, Boolean> mCategories = new LinkedHashMap<>();

    private MovieData(Context context) {
        mPrefs = context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        restore();
    }

    public static synchronized MovieData instance(Context context) {
        if (sInstance == null) {
            sInstance = new MovieData(context);
        }

        return sInstance;
    }

    public List<String> getCategories() {
        return new ArrayList<>(mCategories.keySet());
    }

    public List<String> getEnabledCategories() {
        List<String> result = new ArrayList<>();

        for (Map.Entry<String, Boolean> entry : mCategories.entrySet()) {
            if (entry.getValue()) {
                result.add(entry.getKey());
            }
        }

        return result;
    }

    public boolean isEnabled(String name) {
        return Boolean.TRUE.equals(mCategories.get(name));
    }

    public void setEnabled(String name, boolean enabled) {
        if (mCategories.containsKey(name)) {
            mCategories.put(name, enabled);
            persist();
        }
    }

    public boolean addCategory(String name) {
        String newName = name.replace('\n', ' ').trim();

        if (newName.isEmpty()) {
            return false;
        }

        for (String existing : mCategories.keySet()) {
            if (existing.equalsIgnoreCase(newName)) {
                return false;
            }
        }

        mCategories.put(newName, true);
        persist();

        return true;
    }

    public void removeCategory(String name) {
        mCategories.remove(name);
        persist();
    }

    /**
     * True only once. Used to show the Movies section on existing installations.
     */
    public boolean consumeSectionAddRequest() {
        if (mPrefs.getBoolean(KEY_SECTION_ADDED, false)) {
            return false;
        }

        mPrefs.edit().putBoolean(KEY_SECTION_ADDED, true).apply();

        return true;
    }

    private void restore() {
        String data = mPrefs.getString(KEY_CATEGORIES, null);

        if (data == null) {
            for (String name : DEFAULT_CATEGORIES) {
                mCategories.put(name, true);
            }
            return;
        }

        for (String line : data.split("\n")) {
            if (line.length() > 1) {
                mCategories.put(line.substring(1), line.charAt(0) == '1');
            }
        }
    }

    private void persist() {
        StringBuilder builder = new StringBuilder();

        for (Map.Entry<String, Boolean> entry : mCategories.entrySet()) {
            builder.append(entry.getValue() ? '1' : '0').append(entry.getKey()).append('\n');
        }

        mPrefs.edit().putString(KEY_CATEGORIES, builder.toString()).apply();
    }
}
