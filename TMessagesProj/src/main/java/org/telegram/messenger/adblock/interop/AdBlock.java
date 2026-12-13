package org.telegram.messenger.adblock.interop;

import org.telegram.messenger.adblock.data.BlockResult;
import org.telegram.messenger.adblock.data.UrlCosmeticResources;

import java.io.File;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class AdBlock {
    private static final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();
    private static volatile long enginePtr = 0;

    public static boolean isReady() {
        return enginePtr != 0;
    }

    public static void build(File[] filterFiles) {
        if (filterFiles == null || filterFiles.length == 0) {
            return;
        }
        try {
            final long filterSetPtr = NativeAdBlock.createFilterSet(new String[]{});
            if (filterSetPtr == 0) {
                return;
            }
            boolean added = false;
            for (File file : filterFiles) {
                if (file != null && file.isFile()) {
                    NativeAdBlock.addFilters(filterSetPtr, file.getAbsolutePath());
                    added = true;
                }
            }
            if (!added) {
                NativeAdBlock.destroyFilterSet(filterSetPtr);
                return;
            }
            final long engine = NativeAdBlock.createEngine(filterSetPtr);
            if (engine != 0) {
                swap(engine);
            }
        } catch (Throwable e) {
            org.telegram.messenger.FileLog.e(e);
        }
    }

    public static void destroy() {
        swap(0);
    }

    private static void swap(long engine) {
        final long oldEngine;
        lock.writeLock().lock();
        try {
            oldEngine = enginePtr;
            enginePtr = engine;
        } finally {
            lock.writeLock().unlock();
        }
        if (oldEngine != 0) {
            NativeAdBlock.destroyEngine(oldEngine);
        }
    }

    public static BlockResult getBlockResult(String url, String sourceUrl, String resourceType) {
        lock.readLock().lock();
        try {
            return enginePtr != 0 ? NativeAdBlock.shouldBlock(enginePtr, url, sourceUrl, resourceType) : null;
        } finally {
            lock.readLock().unlock();
        }
    }

    public static UrlCosmeticResources getCosmeticResources(String url) {
        lock.writeLock().lock();
        try {
            return enginePtr != 0 ? NativeAdBlock.getCosmeticResources(enginePtr, url) : null;
        } finally {
            lock.writeLock().unlock();
        }
    }

    public static String[] getHiddenSelectors(String[] classes, String[] ids, String[] exceptions) {
        lock.writeLock().lock();
        try {
            return enginePtr != 0 ? NativeAdBlock.getHiddenSelectors(enginePtr, classes, ids, exceptions) : null;
        } finally {
            lock.writeLock().unlock();
        }
    }
}
