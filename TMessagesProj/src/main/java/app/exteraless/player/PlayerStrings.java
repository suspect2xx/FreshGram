package app.exteraless.player;

import androidx.annotation.StringRes;

import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.LocaleController;

import java.util.Locale;

final class PlayerStrings {
    private PlayerStrings() {}

    static String get(@StringRes int res) {
        String s = LocaleController.getString(res);
        if (s == null || s.startsWith("LOC_ERR")) {
            try {
                return ApplicationLoader.applicationContext.getString(res);
            } catch (Throwable ignore) {
            }
        }
        return s != null ? s : "";
    }

    static String format(@StringRes int res, Object... args) {
        String s = LocaleController.formatString(res, args);
        if (s == null || s.startsWith("LOC_ERR")) {
            try {
                return ApplicationLoader.applicationContext.getString(res, args);
            } catch (Throwable ignore) {
            }
        }
        return s != null ? s : "";
    }

    static String tracks(int count) {
        String s = LocaleController.formatPluralString("OEPlayerTracks", count);
        if (s == null || s.startsWith("LOC_ERR")) {
            String lang = Locale.getDefault().getLanguage();
            if ("ru".equalsIgnoreCase(lang) || "uk".equalsIgnoreCase(lang) || "be".equalsIgnoreCase(lang)) {
                int mod100 = Math.abs(count) % 100;
                int mod10 = Math.abs(count) % 10;
                if (mod100 >= 11 && mod100 <= 19) {
                    return count + " треков";
                } else if (mod10 == 1) {
                    return count + " трек";
                } else if (mod10 >= 2 && mod10 <= 4) {
                    return count + " трека";
                }
                return count + " треков";
            }
            return count == 1 ? (count + " track") : (count + " tracks");
        }
        return s;
    }
}
