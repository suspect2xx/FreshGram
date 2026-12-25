package tw.nekomimi.nekogram.config;

import android.content.Context;
import android.content.SharedPreferences;

import org.telegram.messenger.ApplicationLoader;

public class ConfigItem {
    public static final int configTypeBool = 0;
    public static final int configTypeInt = 1;
    public static final int configTypeString = 2;

    public final String key;
    public final int type;
    public final Object defaultValue;
    public Object value;

    public ConfigItem(String key, int type, Object defaultValue) {
        this.key = key;
        this.type = type;
        this.defaultValue = defaultValue;
        load();
    }

    private static SharedPreferences prefs() {
        return ApplicationLoader.applicationContext.getSharedPreferences("freshgram_player", Context.MODE_PRIVATE);
    }

    private void load() {
        try {
            SharedPreferences sp = prefs();
            if (type == configTypeBool) {
                value = sp.getBoolean(key, Boolean.TRUE.equals(defaultValue));
            } else if (type == configTypeInt) {
                int def = defaultValue instanceof Integer ? (Integer) defaultValue : 0;
                value = sp.getInt(key, def);
            } else {
                String def = defaultValue instanceof String ? (String) defaultValue : "";
                value = sp.getString(key, def);
            }
        } catch (Throwable t) {
            value = defaultValue;
        }
    }

    public boolean Bool() {
        if (value instanceof Boolean) return (Boolean) value;
        return Boolean.TRUE.equals(defaultValue);
    }

    public int Int() {
        if (value instanceof Integer) return (Integer) value;
        return defaultValue instanceof Integer ? (Integer) defaultValue : 0;
    }

    public String String() {
        if (value instanceof String) return (String) value;
        return defaultValue instanceof String ? (String) defaultValue : "";
    }

    public void setConfigBool(boolean v) {
        value = v;
        try { prefs().edit().putBoolean(key, v).apply(); } catch (Throwable ignore) {}
    }

    public void setConfigInt(int v) {
        value = v;
        try { prefs().edit().putInt(key, v).apply(); } catch (Throwable ignore) {}
    }

    public void setConfigString(String v) {
        value = v == null ? "" : v;
        try { prefs().edit().putString(key, (String) value).apply(); } catch (Throwable ignore) {}
    }

    public boolean toggleConfigBool() {
        boolean next = !Bool();
        setConfigBool(next);
        return next;
    }
}
