package org.telegram.messenger;

import android.app.Activity;
import android.app.DownloadManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.Settings;
import android.text.TextUtils;

import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.pulsixgram.messenger.utils.AppUtils;

import org.json.JSONArray;
import org.json.JSONObject;
import org.telegram.messenger.browser.Browser;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.LaunchActivity;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public final class FreshGramUpdateChecker {

    private static final String GITHUB_LATEST_URL = "https://api.github.com/repos/suspect2xx/FreshGram/releases/latest";
    private static final String GITHUB_RELEASES_URL = "https://api.github.com/repos/suspect2xx/FreshGram/releases?per_page=1";
    private static final long CHECK_INTERVAL_MS = 6L * 60L * 60L * 1000L;
    private static volatile boolean checking = false;
    private static String shownVersionThisSession = null;

    private FreshGramUpdateChecker() {
    }

    public static void check(Activity activity, boolean force) {
        if (activity == null || checking) {
            return;
        }
        final SharedPreferences prefs = ApplicationLoader.applicationContext.getSharedPreferences("freshconfig", Context.MODE_PRIVATE);
        final long now = System.currentTimeMillis();
        final long lastCheck = prefs.getLong("lastGithubUpdateCheck", 0L);
        if (!force && now - lastCheck < CHECK_INTERVAL_MS) {
            return;
        }
        checking = true;
        Utilities.globalQueue.postRunnable(() -> {
            try {
                JSONObject release = fetchJsonObject(GITHUB_LATEST_URL);
                if (release == null) {
                    JSONArray list = fetchJsonArray(GITHUB_RELEASES_URL);
                    if (list != null && list.length() > 0) {
                        release = list.optJSONObject(0);
                    }
                }
                prefs.edit().putLong("lastGithubUpdateCheck", System.currentTimeMillis()).apply();

                if (release == null) {
                    if (force) {
                        showBulletin(activity, R.raw.error, LocaleController.getString(R.string.UpdateCheckFailed));
                    }
                    return;
                }

                final String rawTag = release.optString("tag_name", "");
                final String remoteVersion = rawTag.replaceFirst("^[vV]", "").trim();
                final String currentVersion = BuildVars.BUILD_VERSION_STRING != null
                        ? BuildVars.BUILD_VERSION_STRING.replaceFirst("^[vV]", "").trim()
                        : "13.4.8";

                if (TextUtils.isEmpty(remoteVersion) || !AppUtils.compareVersions(">", remoteVersion, currentVersion)) {
                    if (force) {
                        showBulletin(activity, R.raw.contact_check, LocaleController.getString(R.string.UpdateUpToDate));
                    }
                    return;
                }

                if (!force && remoteVersion.equals(shownVersionThisSession)) {
                    return;
                }

                final String htmlUrl = release.optString("html_url", "https://github.com/suspect2xx/FreshGram/releases");
                String apkUrl = null;
                String apkName = "FreshGram-" + remoteVersion + ".apk";
                final JSONArray assets = release.optJSONArray("assets");
                if (assets != null) {
                    for (int i = 0; i < assets.length(); i++) {
                        JSONObject asset = assets.optJSONObject(i);
                        if (asset == null) continue;
                        String name = asset.optString("name", "");
                        String url = asset.optString("browser_download_url", "");
                        if (name.toLowerCase().endsWith(".apk") && !TextUtils.isEmpty(url)) {
                            apkUrl = url;
                            apkName = name;
                            break;
                        }
                    }
                }

                final String body = release.optString("body", "");
                final String finalApkUrl = apkUrl;
                final String finalApkName = apkName;
                shownVersionThisSession = remoteVersion;

                AndroidUtilities.runOnUIThread(() -> {
                    if (activity.isFinishing()) {
                        return;
                    }
                    showUpdateDialog(activity, remoteVersion, body, finalApkUrl, finalApkName, htmlUrl);
                });
            } catch (Exception e) {
                FileLog.e(e);
                if (force) {
                    showBulletin(activity, R.raw.error, LocaleController.getString(R.string.UpdateCheckFailed));
                }
            } finally {
                checking = false;
            }
        });
    }

    private static void showUpdateDialog(Activity activity, String version, String changelog, String apkUrl, String apkName, String htmlUrl) {
        final AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        builder.setTitle(LocaleController.formatString(R.string.UpdateAvailableTitle, version));
        final StringBuilder msg = new StringBuilder();
        if (!TextUtils.isEmpty(changelog)) {
            msg.append(changelog.trim());
        } else {
            msg.append(LocaleController.getString(R.string.UpdateAvailableMessage));
        }
        builder.setMessage(msg.toString());
        builder.setPositiveButton(LocaleController.getString(R.string.UpdateDownloadAndInstall), (dialog, which) -> {
            if (!TextUtils.isEmpty(apkUrl)) {
                downloadAndInstallApk(activity, apkUrl, apkName, htmlUrl);
            } else {
                Browser.openUrl(activity, htmlUrl);
            }
        });
        builder.setNeutralButton(LocaleController.getString(R.string.OpenInBrowser), (dialog, which) -> Browser.openUrl(activity, htmlUrl));
        builder.setNegativeButton(LocaleController.getString(R.string.Cancel), null);
        builder.show();
    }

    private static void downloadAndInstallApk(Activity activity, String apkUrl, String fileName, String fallbackHtmlUrl) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !activity.getPackageManager().canRequestPackageInstalls()) {
                Intent permIntent = new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:" + activity.getPackageName()));
                permIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                activity.startActivity(permIntent);
            }

            final Context appContext = ApplicationLoader.applicationContext;
            final DownloadManager dm = (DownloadManager) appContext.getSystemService(Context.DOWNLOAD_SERVICE);
            if (dm == null) {
                Browser.openUrl(activity, apkUrl);
                return;
            }

            final File targetDir = appContext.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
            final File targetFile = targetDir != null ? new File(targetDir, fileName) : null;
            if (targetFile != null && targetFile.exists()) {
                targetFile.delete();
            }

            final DownloadManager.Request request = new DownloadManager.Request(Uri.parse(apkUrl));
            request.setTitle("FreshGram " + fileName);
            request.setDescription(LocaleController.getString(R.string.UpdateDownloading));
            request.setMimeType("application/vnd.android.package-archive");
            request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
            if (targetFile != null) {
                request.setDestinationUri(Uri.fromFile(targetFile));
            } else {
                request.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName);
            }

            final long downloadId = dm.enqueue(request);
            showBulletin(activity, R.raw.ic_download, LocaleController.getString(R.string.UpdateDownloading));

            final BroadcastReceiver receiver = new BroadcastReceiver() {
                @Override
                public void onReceive(Context context, Intent intent) {
                    final long completedId = intent.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1L);
                    if (completedId != downloadId) {
                        return;
                    }
                    try {
                        appContext.unregisterReceiver(this);
                    } catch (Exception ignored) {
                    }
                    installDownloadedApk(appContext, dm, downloadId, targetFile);
                }
            };
            ContextCompat.registerReceiver(appContext, receiver, new IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE), ContextCompat.RECEIVER_EXPORTED);
        } catch (Exception e) {
            FileLog.e(e);
            Browser.openUrl(activity, !TextUtils.isEmpty(apkUrl) ? apkUrl : fallbackHtmlUrl);
        }
    }

    private static void installDownloadedApk(Context context, DownloadManager dm, long downloadId, File targetFile) {
        try {
            DownloadManager.Query query = new DownloadManager.Query().setFilterById(downloadId);
            try (Cursor cursor = dm.query(query)) {
                if (cursor == null || !cursor.moveToFirst()) {
                    return;
                }
                int statusIdx = cursor.getColumnIndex(DownloadManager.COLUMN_STATUS);
                if (statusIdx >= 0 && cursor.getInt(statusIdx) != DownloadManager.STATUS_SUCCESSFUL) {
                    return;
                }
            }

            Uri apkUri = null;
            if (targetFile != null && targetFile.exists()) {
                apkUri = FileProvider.getUriForFile(context, ApplicationLoader.getApplicationId() + ".provider", targetFile);
            } else {
                apkUri = dm.getUriForDownloadedFile(downloadId);
            }
            if (apkUri == null) {
                return;
            }

            Intent install = new Intent(Intent.ACTION_VIEW);
            install.setDataAndType(apkUri, "application/vnd.android.package-archive");
            install.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_GRANT_READ_URI_PERMISSION);
            context.startActivity(install);
        } catch (Exception e) {
            FileLog.e(e);
        }
    }

    private static void showBulletin(Activity activity, int rawRes, String text) {
        AndroidUtilities.runOnUIThread(() -> {
            if (activity instanceof LaunchActivity) {
                BaseFragment lastFragment = ((LaunchActivity) activity).getLastFragment();
                if (lastFragment != null) {
                    BulletinFactory.of(lastFragment).createSimpleBulletin(rawRes, text).show();
                }
            }
        });
    }

    private static JSONObject fetchJsonObject(String urlStr) {
        String raw = httpGet(urlStr);
        if (TextUtils.isEmpty(raw)) return null;
        try {
            return new JSONObject(raw);
        } catch (Exception e) {
            return null;
        }
    }

    private static JSONArray fetchJsonArray(String urlStr) {
        String raw = httpGet(urlStr);
        if (TextUtils.isEmpty(raw)) return null;
        try {
            return new JSONArray(raw);
        } catch (Exception e) {
            return null;
        }
    }

    private static String httpGet(String urlStr) {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(urlStr);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(10000);
            conn.setRequestProperty("Accept", "application/vnd.github+json");
            conn.setRequestProperty("User-Agent", "FreshGram-Android");
            if (conn.getResponseCode() != 200) {
                return null;
            }
            StringBuilder sb = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
            }
            return sb.toString();
        } catch (Exception e) {
            return null;
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }
}
