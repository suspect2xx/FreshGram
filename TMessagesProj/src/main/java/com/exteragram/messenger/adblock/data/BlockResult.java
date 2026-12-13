package com.exteragram.messenger.adblock.data;

public class BlockResult {
    private final boolean matched;
    private final boolean important;
    private final String redirect;
    private final String rewrittenUrl;
    private final String exception;
    private final String filter;

    public BlockResult(boolean matched, boolean important, String redirect,
                       String rewrittenUrl, String exception, String filter) {
        this.matched = matched;
        this.important = important;
        this.redirect = redirect;
        this.rewrittenUrl = rewrittenUrl;
        this.exception = exception;
        this.filter = filter;
    }

    public org.telegram.messenger.adblock.data.BlockResult toTelegram() {
        return new org.telegram.messenger.adblock.data.BlockResult(
                matched, important, redirect, rewrittenUrl, exception, filter);
    }
}
