package org.telegram.ui.Components;

import android.text.TextUtils;
import android.util.LruCache;

import org.json.JSONArray;
import org.json.JSONObject;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.MediaController;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.R;
import org.telegram.messenger.Utilities;
import org.telegram.tgnet.TLRPC;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

public class NowPlayingHelper {

    public static final long EMOJI_MUSIC = 5271627010681108586L;
    public static final long EMOJI_TELEGRAM = 5325674462522144646L;

    private static final LruCache<String, JSONObject> ITUNES_CACHE = new LruCache<>(50);

    public interface Callback {
        void onLoaded(NowPlayingCardData baseData, TLRPC.Document doc);
    }

    public static void loadForProfile(boolean isSelfProfile, TLRPC.Document savedMusic, Callback callback) {
        MessageObject playing = MediaController.getInstance().getPlayingMessageObject();
        if (isSelfProfile && playing != null && playing.isMusic()) {
            TLRPC.Document doc = playing.getDocument();
            String title = playing.getMusicTitle();
            String author = playing.getMusicAuthor();
            if (TextUtils.isEmpty(title)) {
                title = LocaleController.getString(R.string.AudioUnknownTitle);
            }
            if (TextUtils.isEmpty(author)) {
                author = LocaleController.getString(R.string.AudioUnknownArtist);
            }
            enrichAndDeliver(title, author, doc, playing, callback);
            return;
        }

        if (savedMusic == null) {
            AndroidUtilities.runOnUIThread(() -> callback.onLoaded(null, null));
            return;
        }

        CharSequence titleCs = ProfileMusicView.getTitle(savedMusic);
        CharSequence authorCs = ProfileMusicView.getAuthor(savedMusic);
        String title = titleCs != null ? titleCs.toString() : LocaleController.getString(R.string.AudioUnknownTitle);
        String author = authorCs != null ? authorCs.toString() : LocaleController.getString(R.string.AudioUnknownArtist);
        enrichAndDeliver(title, author, savedMusic, null, callback);
    }

    private static void enrichAndDeliver(String title, String author, TLRPC.Document doc, MessageObject playingMsg, Callback callback) {
        List<String> artists = splitArtists(author);
        Utilities.globalQueue.postRunnable(() -> {
            String albumName = null;
            String coverUrl = null;
            String previewUrl = null;
            String songUrl = null;

            JSONObject match = fetchItunesMatch(author, title);
            if (match != null) {
                String cName = match.optString("collectionName", "");
                if (!cName.isEmpty()) {
                    albumName = cName;
                }
                String art = match.optString("artworkUrl100", "");
                if (!art.isEmpty()) {
                    coverUrl = art.replace("100x100bb", "600x600bb");
                }
                String prev = match.optString("previewUrl", "");
                if (!prev.isEmpty()) {
                    previewUrl = prev;
                }
                String url = match.optString("trackViewUrl", "");
                if (!url.isEmpty()) {
                    songUrl = url;
                }
            }

            final NowPlayingCardData base = new NowPlayingCardData(
                    title, artists, albumName, coverUrl, previewUrl, songUrl, "TELEGRAM",
                    null, null, null, null, playingMsg
            );
            AndroidUtilities.runOnUIThread(() -> callback.onLoaded(base, doc));
        });
    }

    private static List<String> splitArtists(String author) {
        List<String> list = new ArrayList<>();
        if (TextUtils.isEmpty(author)) {
            return list;
        }
        String[] parts = author.split("(?i)\\s*(?:,|&|\\bfeat\\b\\.?|\\bft\\b\\.?)\\s*");
        for (String p : parts) {
            String trimmed = p.trim();
            if (!trimmed.isEmpty()) {
                list.add(trimmed);
            }
        }
        if (list.isEmpty()) {
            list.add(author.trim());
        }
        return list;
    }

    private static JSONObject fetchItunesMatch(String author, String title) {
        if (TextUtils.isEmpty(title) || TextUtils.isEmpty(author)) {
            return null;
        }
        String key = (author + " " + title).trim().toLowerCase();
        JSONObject cached = ITUNES_CACHE.get(key);
        if (cached != null) {
            return cached;
        }
        HttpURLConnection conn = null;
        try {
            String query = URLEncoder.encode(author + " " + title, "UTF-8");
            URL url = new URL("https://itunes.apple.com/search?term=" + query + "&entity=song&limit=5");
            conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(4000);
            conn.setReadTimeout(4000);
            conn.setRequestMethod("GET");
            if (conn.getResponseCode() != 200) {
                return null;
            }
            BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
            reader.close();
            JSONObject root = new JSONObject(sb.toString());
            JSONArray results = root.optJSONArray("results");
            if (results == null || results.length() == 0) {
                return null;
            }
            JSONObject best = results.optJSONObject(0);
            for (int i = 0; i < results.length(); i++) {
                JSONObject item = results.optJSONObject(i);
                if (item != null && title.equalsIgnoreCase(item.optString("trackName", ""))) {
                    best = item;
                    break;
                }
            }
            if (best != null) {
                ITUNES_CACHE.put(key, best);
            }
            return best;
        } catch (Throwable ignored) {
            return null;
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }
}
