package org.telegram.messenger.adblock;

import android.text.TextUtils;
import android.webkit.JavascriptInterface;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebView;

import androidx.annotation.Keep;

import org.json.JSONObject;
import org.telegram.messenger.Utilities;
import org.telegram.messenger.adblock.backend.AdBlockManager;
import org.telegram.messenger.adblock.data.BlockResult;
import org.telegram.messenger.adblock.interop.AdBlock;

import java.util.concurrent.atomic.AtomicInteger;

public class WebAdBlocker {
    private static final String COSMETIC_SCRIPT = """
            (function() {
                var name = '$BRIDGE';
                var bridge = window[name];
                if (!bridge || window[name + '_c']) return;
                Object.defineProperty(window, name + '_c', {value: true});
                function addStyle(css) {
                    if (!css) return;
                    var style = document.createElement('style');
                    style.textContent = css;
                    (document.head || document.documentElement).appendChild(style);
                }
                addStyle($CSS);
                if (!$OBSERVE) return;
                var seenClasses = new Set(), seenIds = new Set(), classes = [], ids = [], scheduled = false;
                var delay = window.setTimeout.bind(window);
                function collect(element) {
                    var list = element.classList;
                    if (list) {
                        for (var i = 0; i < list.length; i++) {
                            if (!seenClasses.has(list[i])) {
                                seenClasses.add(list[i]);
                                classes.push(list[i]);
                            }
                        }
                    }
                    var id = element.id;
                    if (typeof id === 'string' && id && !seenIds.has(id)) {
                        seenIds.add(id);
                        ids.push(id);
                    }
                }
                function collectTree(node) {
                    if (!node || node.nodeType !== 1) return;
                    collect(node);
                    var elements = node.querySelectorAll('[class],[id]');
                    for (var i = 0; i < elements.length; i++) collect(elements[i]);
                }
                function flush() {
                    scheduled = false;
                    if (!classes.length && !ids.length) return;
                    var found = bridge.onElementsFound(classes.join(' '), ids.join(' '));
                    classes = [];
                    ids = [];
                    addStyle(found);
                }
                new MutationObserver(function(mutations) {
                    for (var i = 0; i < mutations.length; i++) {
                        var mutation = mutations[i];
                        if (mutation.type === 'attributes') {
                            collect(mutation.target);
                        } else {
                            for (var j = 0; j < mutation.addedNodes.length; j++) collectTree(mutation.addedNodes[j]);
                        }
                    }
                    if (!scheduled && (classes.length || ids.length)) {
                        scheduled = true;
                        delay(flush, 100);
                    }
                }).observe(document, {childList: true, subtree: true, attributes: true, attributeFilter: ['class', 'id']});
                collectTree(document.documentElement);
                flush();
            })();
            """;

    private final WebView webView;
    private final String bridgeName;
    private final AtomicInteger blockedCount = new AtomicInteger();
    private volatile String pageUrl;
    private volatile AdBlockClient.CosmeticHide cosmeticHide;

    public WebAdBlocker(WebView webView) {
        this.webView = webView;
        this.bridgeName = "_" + Long.toHexString(Utilities.fastRandom.nextLong());
        webView.addJavascriptInterface(this, bridgeName);
        AdBlockManager.initialize();
    }

    public int getBlockedCount() {
        return blockedCount.get();
    }

    public WebResourceResponse interceptRequest(WebResourceRequest request) {
        final String url = request.getUrl().toString();
        if (request.isForMainFrame()) {
            pageUrl = url;
            return null;
        }
        if (!AdBlockManager.isActive()) {
            return null;
        }
        final String currentPageUrl = pageUrl;
        final String sourceUrl = TextUtils.isEmpty(currentPageUrl) ? url : currentPageUrl;
        final String requestType = AdBlockClient.getRequestType(request, sourceUrl);
        final BlockResult blockResult = AdBlock.getBlockResult(url, sourceUrl, requestType);
        if (blockResult == null || !blockResult.isMatched()) {
            return null;
        }
        blockedCount.incrementAndGet();
        return AdBlockClient.createBlockedResponse(requestType, blockResult);
    }

    public void onPageStarted(String url) {
        pageUrl = url;
        cosmeticHide = null;
    }

    public void injectCosmetics(String url) {
        if (url == null || !(url.startsWith("http://") || url.startsWith("https://")) || !AdBlockManager.isActive()) {
            return;
        }
        final AdBlockClient.CosmeticHide currentHide = cosmeticHide;
        if (currentHide != null && TextUtils.equals(currentHide.getUrl(), url)) {
            return;
        }
        final AdBlockClient.CosmeticHide hide = AdBlockClient.getCosmeticHide(url);
        if (hide == null) {
            return;
        }
        cosmeticHide = hide;
        final String css = hide.getHideCss();
        if (css != null || !hide.isGenericHide()) {
            webView.evaluateJavascript(COSMETIC_SCRIPT
                    .replace("$BRIDGE", bridgeName)
                    .replace("$OBSERVE", String.valueOf(!hide.isGenericHide()))
                    .replace("$CSS", css != null ? JSONObject.quote(css) : "null"), null);
        }
        final String injectedScript = hide.getInjectedScript();
        if (!TextUtils.isEmpty(injectedScript)) {
            final String flag = "'" + bridgeName + "_s'";
            webView.evaluateJavascript("if (!window[" + flag + "]) {\nObject.defineProperty(window, " + flag + ", {value: true});\n" + injectedScript + "\n}", null);
        }
    }

    @Keep
    @JavascriptInterface
    public String onElementsFound(String classes, String ids) {
        final AdBlockClient.CosmeticHide hide = cosmeticHide;
        if (hide == null || hide.isGenericHide() || !AdBlockManager.isActive()) {
            return null;
        }
        return AdBlockClient.getHiddenSelectorsCss(hide, split(classes), split(ids));
    }

    private static String[] split(String value) {
        return TextUtils.isEmpty(value) ? new String[0] : value.split(" ");
    }
}
