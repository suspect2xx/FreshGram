package org.telegram.messenger.adblock.backend;

import android.util.Base64;

import androidx.annotation.Nullable;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.DispatchQueue;
import org.telegram.messenger.FileLog;
import org.telegram.messenger.FreshGramConfig;
import org.telegram.messenger.adblock.interop.AdBlock;
import org.telegram.messenger.adblock.interop.NativeAdBlock;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public final class AdBlockManager {

    private static final String USER_AGENT = "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0 Mobile Safari/537.36";
    private static final String[] FILTERS = new String[]{
            "https://ublockorigin.github.io/uAssetsCDN/filters/filters.min.txt",
            "https://ublockorigin.github.io/uAssetsCDN/filters/badware.min.txt",
            "https://ublockorigin.github.io/uAssetsCDN/filters/privacy.min.txt",
            "https://ublockorigin.github.io/uAssetsCDN/filters/unbreak.min.txt",
            "https://ublockorigin.github.io/uAssetsCDN/filters/quick-fixes.min.txt",
            "https://filters.adtidy.org/extension/ublock/filters/11.txt",
            "https://filters.adtidy.org/extension/ublock/filters/2_without_easylist.txt",
            "https://cdn.jsdelivr.net/gh/uBlockOrigin/uAssetsCDN@main/thirdparties/easylist.txt",
            "https://cdn.jsdelivr.net/gh/uBlockOrigin/uAssetsCDN@main/thirdparties/easyprivacy.txt",
            "https://cdn.jsdelivr.net/gh/dimisa-RUAdList/RUAdListCDN@main/lists/ruadlist.ubo.min.txt"
    };
    private static final long PRELOAD_DELAY = 10_000;
    private static final long REFRESH_INTERVAL = 5L * 24 * 60 * 60 * 1000;

    private static final ArrayList<Runnable> readyCallbacks = new ArrayList<>();
    private static DispatchQueue queue;
    private static boolean loading;

    private AdBlockManager() {
    }

    private static synchronized DispatchQueue getQueue() {
        if (queue == null) {
            queue = new DispatchQueue("AdBlockManager");
        }
        return queue;
    }

    public static boolean isAvailable() {
        return !NativeAdBlock.isLoadFailed();
    }

    public static boolean isActive() {
        return FreshGramConfig.enableAdBlock.get() && AdBlock.isReady();
    }

    public static void initialize() {
        if (FreshGramConfig.enableAdBlock.get()) {
            getQueue().postRunnable(() -> load(null));
        }
    }

    public static void preload() {
        if (FreshGramConfig.enableAdBlock.get()) {
            getQueue().postRunnable(() -> load(null), PRELOAD_DELAY);
        }
    }

    public static void setEnabled(boolean enabled, @Nullable Runnable onReady) {
        FreshGramConfig.enableAdBlock.set(enabled);
        getQueue().postRunnable(() -> {
            if (enabled) {
                load(onReady);
            } else {
                readyCallbacks.clear();
                AdBlock.destroy();
            }
        });
    }

    private static void load(Runnable onReady) {
        if (!FreshGramConfig.enableAdBlock.get()) {
            return;
        }
        if (AdBlock.isReady()) {
            if (onReady != null) {
                AndroidUtilities.runOnUIThread(onReady);
            }
            refreshInBackground();
            return;
        }
        if (!NativeAdBlock.loadLibraries()) {
            return;
        }
        if (onReady != null) {
            readyCallbacks.add(onReady);
        }
        if (loading) {
            return;
        }
        loading = true;

        final File[] cached = getFilterFiles();
        if (cached.length > 0) {
            AdBlock.build(cached);
            notifyReady();
        }
        refreshInBackground();
    }

    private static void refreshInBackground() {
        if (!FreshGramConfig.enableAdBlock.get()) {
            return;
        }
        final File[] cached = getFilterFiles();
        boolean stale = cached.length != FILTERS.length;
        if (!stale) {
            final long oldest = oldest(cached);
            stale = System.currentTimeMillis() - oldest > REFRESH_INTERVAL;
        }
        if (!stale) {
            return;
        }
        for (String url : FILTERS) {
            download(url);
        }
        loading = false;
        if (FreshGramConfig.enableAdBlock.get()) {
            AdBlock.build(getFilterFiles());
            notifyReady();
        }
    }

    private static long oldest(File[] files) {
        long oldest = Long.MAX_VALUE;
        for (File file : files) {
            oldest = Math.min(oldest, file.lastModified());
        }
        return oldest == Long.MAX_VALUE ? 0 : oldest;
    }

    private static void notifyReady() {
        if (!AdBlock.isReady() || readyCallbacks.isEmpty()) {
            return;
        }
        final ArrayList<Runnable> callbacks = new ArrayList<>(readyCallbacks);
        readyCallbacks.clear();
        AndroidUtilities.runOnUIThread(() -> {
            for (Runnable callback : callbacks) {
                callback.run();
            }
        });
    }

    private static File getFilterDir() {
        final File dir = new File(ApplicationLoader.applicationContext.getFilesDir(), "adblock");
        if (!dir.exists() && !dir.mkdirs()) {
            FileLog.e("AdBlock: cannot create " + dir);
        }
        return dir;
    }

    private static File getFilterFile(String url) {
        final String name = Base64.encodeToString(url.getBytes(StandardCharsets.UTF_8), Base64.URL_SAFE | Base64.NO_WRAP);
        return new File(getFilterDir(), name + ".txt");
    }

    private static File[] getFilterFiles() {
        final List<File> result = new ArrayList<>();
        for (String url : FILTERS) {
            final File file = getFilterFile(url);
            if (file.isFile() && file.length() > 0) {
                result.add(file);
            }
        }
        return result.toArray(new File[0]);
    }

    private static void download(String url) {
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(url).openConnection();
            connection.setConnectTimeout(20_000);
            connection.setReadTimeout(60_000);
            connection.setInstanceFollowRedirects(true);
            connection.setRequestProperty("User-Agent", USER_AGENT);
            final int code = connection.getResponseCode();
            if (code < 200 || code >= 300) {
                return;
            }
            final File file = getFilterFile(url);
            final File temp = new File(file.getPath() + ".tmp");
            try (InputStream in = connection.getInputStream(); FileOutputStream out = new FileOutputStream(temp)) {
                final byte[] buffer = new byte[64 * 1024];
                int read;
                while ((read = in.read(buffer)) != -1) {
                    out.write(buffer, 0, read);
                }
            }
            if (!temp.renameTo(file)) {
                //noinspection ResultOfMethodCallIgnored
                temp.delete();
            }
        } catch (Throwable e) {
            FileLog.e(e);
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }
}
