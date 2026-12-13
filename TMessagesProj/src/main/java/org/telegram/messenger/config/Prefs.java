package org.telegram.messenger.config;

import android.content.SharedPreferences;

import org.telegram.messenger.FreshGramConfig;

/**
 * Typed preference wrappers for {@link FreshGramConfig}.
 * Adapted from PulsixGram's delegate-based ExteraConfig, rewritten for Java.
 * Values are cached after the first read; every write updates the cache.
 */
public final class Prefs {

    private Prefs() {
    }

    public abstract static class Base<T> {

        public final String key;
        public final T defaultValue;

        private volatile boolean loaded;
        private volatile T cache;

        protected Base(String key, T defaultValue) {
            this.key = key;
            this.defaultValue = defaultValue;
        }

        protected abstract T fetch();

        protected abstract void save(T value);

        public final T get() {
            if (!loaded) {
                synchronized (this) {
                    if (!loaded) {
                        if (org.telegram.messenger.ApplicationLoader.applicationContext == null) {
                            return defaultValue;
                        }
                        cache = fetch();
                        loaded = true;
                    }
                }
            }
            return cache;
        }

        public final void set(T value) {
            final T normalized = value != null ? value : defaultValue;
            save(normalized);
            cache = normalized;
            loaded = true;
        }

        public final void reset() {
            set(defaultValue);
        }

        protected final SharedPreferences preferences() {
            return FreshGramConfig.getPreferences();
        }
    }

    public static final class BoolPref extends Base<Boolean> {

        public BoolPref(String key, boolean defaultValue) {
            super(key, defaultValue);
        }

        @Override
        protected Boolean fetch() {
            return preferences().getBoolean(key, defaultValue);
        }

        @Override
        protected void save(Boolean value) {
            preferences().edit().putBoolean(key, value).apply();
        }
    }

    public static final class IntPref extends Base<Integer> {

        public IntPref(String key, int defaultValue) {
            super(key, defaultValue);
        }

        @Override
        protected Integer fetch() {
            return preferences().getInt(key, defaultValue);
        }

        @Override
        protected void save(Integer value) {
            preferences().edit().putInt(key, value).apply();
        }
    }

    public static final class LongPref extends Base<Long> {

        public LongPref(String key, long defaultValue) {
            super(key, defaultValue);
        }

        @Override
        protected Long fetch() {
            return preferences().getLong(key, defaultValue);
        }

        @Override
        protected void save(Long value) {
            preferences().edit().putLong(key, value).apply();
        }
    }

    public static final class FloatPref extends Base<Float> {

        public FloatPref(String key, float defaultValue) {
            super(key, defaultValue);
        }

        @Override
        protected Float fetch() {
            try {
                return preferences().getFloat(key, defaultValue);
            } catch (ClassCastException e) {
                try {
                    return (float) preferences().getInt(key, defaultValue.intValue());
                } catch (Exception ignored) {
                    return defaultValue;
                }
            }
        }

        @Override
        protected void save(Float value) {
            preferences().edit().putFloat(key, value).apply();
        }
    }

    public static final class StringPref extends Base<String> {

        public StringPref(String key, String defaultValue) {
            super(key, defaultValue);
        }

        @Override
        protected String fetch() {
            final String value = preferences().getString(key, defaultValue);
            return value != null ? value : defaultValue;
        }

        @Override
        protected void save(String value) {
            preferences().edit().putString(key, value).apply();
        }
    }
}
