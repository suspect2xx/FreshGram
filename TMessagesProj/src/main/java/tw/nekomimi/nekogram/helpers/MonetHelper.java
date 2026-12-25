package tw.nekomimi.nekogram.helpers;

import android.os.Build;

import org.telegram.messenger.ApplicationLoader;

public final class MonetHelper {
    private MonetHelper() {}

    public static Integer getColorOrNull(String token) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && "a1_500".equals(token)) {
            try {
                return ApplicationLoader.applicationContext.getColor(android.R.color.system_accent1_500);
            } catch (Throwable ignore) {
            }
        }
        return null;
    }
}
