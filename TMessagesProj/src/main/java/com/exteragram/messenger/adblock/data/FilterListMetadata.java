package com.exteragram.messenger.adblock.data;

public class FilterListMetadata {
    private final String homepage;
    private final String title;
    private final String redirect;
    private final Integer expires;

    public FilterListMetadata(String homepage, String title, String redirect, int expires) {
        this.homepage = homepage;
        this.title = title;
        this.redirect = redirect;
        this.expires = expires == 0 ? null : expires;
    }

    public org.telegram.messenger.adblock.data.FilterListMetadata toTelegram() {
        return new org.telegram.messenger.adblock.data.FilterListMetadata(
                homepage, title, redirect, expires != null ? expires : 0);
    }
}
