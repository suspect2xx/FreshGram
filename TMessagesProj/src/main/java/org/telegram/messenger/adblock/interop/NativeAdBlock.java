/*

 This is the source code of exteraGram for Android.

 We do not and cannot prevent the use of our code,
 but be respectful and credit the original author.

 Copyright @exteraGram, 2022-2026

 Licensed under the GNU GPL v. 3 or later, with the additional terms
 in ADDITIONAL_TERMS.md at the root of the repository.

*/

package org.telegram.messenger.adblock.interop;

import org.telegram.messenger.adblock.data.BlockResult;
import org.telegram.messenger.adblock.data.FilterListMetadata;
import org.telegram.messenger.adblock.data.UrlCosmeticResources;

import org.telegram.messenger.FileLog;

public class NativeAdBlock {
    private static volatile Boolean loaded;

    public static synchronized boolean loadLibraries() {
        if (loaded == null) {
            try {
                System.loadLibrary("etgadblock");
                loaded = true;
            } catch (Throwable e) {
                FileLog.e(e);
                loaded = false;
            }
        }
        return loaded;
    }

    public static boolean isLoadFailed() {
        return Boolean.FALSE.equals(loaded);
    }

    public static long createFilterSet(String[] filters) {
        return com.exteragram.messenger.adblock.interop.NativeAdBlock.createFilterSet(filters);
    }

    public static FilterListMetadata addFilters(long filterSetPtr, String filePath) {
        final com.exteragram.messenger.adblock.data.FilterListMetadata res =
                com.exteragram.messenger.adblock.interop.NativeAdBlock.addFilters(filterSetPtr, filePath);
        return res != null ? res.toTelegram() : null;
    }

    public static void destroyFilterSet(long filterSetPtr) {
        com.exteragram.messenger.adblock.interop.NativeAdBlock.destroyFilterSet(filterSetPtr);
    }

    public static void useResources(long enginePtr, String[] names, String[][] aliases, String[] extensions, String[] contents) {
        com.exteragram.messenger.adblock.interop.NativeAdBlock.useResources(enginePtr, names, aliases, extensions, contents);
    }

    public static long createEngine(long filterSetPtr) {
        return com.exteragram.messenger.adblock.interop.NativeAdBlock.createEngine(filterSetPtr);
    }

    public static void destroyEngine(long enginePtr) {
        com.exteragram.messenger.adblock.interop.NativeAdBlock.destroyEngine(enginePtr);
    }

    public static UrlCosmeticResources getCosmeticResources(long enginePtr, String url) {
        final com.exteragram.messenger.adblock.data.UrlCosmeticResources res =
                com.exteragram.messenger.adblock.interop.NativeAdBlock.getCosmeticResources(enginePtr, url);
        return res != null ? res.toTelegram() : null;
    }

    public static String[] getHiddenSelectors(long enginePtr, String[] classes, String[] ids, String[] exceptions) {
        return com.exteragram.messenger.adblock.interop.NativeAdBlock.getHiddenSelectors(enginePtr, classes, ids, exceptions);
    }

    public static BlockResult shouldBlock(long enginePtr, String url, String sourceUrl, String resourceType) {
        final com.exteragram.messenger.adblock.data.BlockResult res =
                com.exteragram.messenger.adblock.interop.NativeAdBlock.shouldBlock(enginePtr, url, sourceUrl, resourceType);
        return res != null ? res.toTelegram() : null;
    }
}
