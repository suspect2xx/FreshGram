package com.exteragram.messenger.adblock.data;

public class UrlCosmeticResources {
    private final String[] hideSelectors;
    private final String[] proceduralActions;
    private final String[] exceptions;
    private final String injectedScript;
    private final boolean genericHide;

    public UrlCosmeticResources(String[] hideSelectors, String[] proceduralActions,
                                String[] exceptions, String injectedScript, boolean genericHide) {
        this.hideSelectors = hideSelectors;
        this.proceduralActions = proceduralActions;
        this.exceptions = exceptions;
        this.injectedScript = injectedScript;
        this.genericHide = genericHide;
    }

    public org.telegram.messenger.adblock.data.UrlCosmeticResources toTelegram() {
        return new org.telegram.messenger.adblock.data.UrlCosmeticResources(
                hideSelectors, proceduralActions, exceptions, injectedScript, genericHide);
    }
}
