package com.exteragram.messenger.adblock.interop;

import com.exteragram.messenger.adblock.data.BlockResult;
import com.exteragram.messenger.adblock.data.FilterListMetadata;
import com.exteragram.messenger.adblock.data.UrlCosmeticResources;

public class NativeAdBlock {
    public static native long createFilterSet(String[] filters);

    public static native FilterListMetadata addFilters(long filterSetPtr, String filePath);

    public static native void destroyFilterSet(long filterSetPtr);

    public static native void useResources(long enginePtr, String[] names, String[][] aliases, String[] extensions, String[] contents);

    public static native long createEngine(long filterSetPtr);

    public static native void destroyEngine(long enginePtr);

    public static native UrlCosmeticResources getCosmeticResources(long enginePtr, String url);

    public static native String[] getHiddenSelectors(long enginePtr, String[] classes, String[] ids, String[] exceptions);

    public static native BlockResult shouldBlock(long enginePtr, String url, String sourceUrl, String resourceType);
}
