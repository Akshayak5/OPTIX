package com.optix.util;

/** Helpers for safe post-login / post-register redirects. */
public final class RedirectUtil {

    private static final String[] ALLOWED = {
        "index.html", "eyeglasses.html", "product.html",
        "cart.html", "wishlist.html", "checkout.html"
    };

    private RedirectUtil() { }

    /**
     * Returns a storefront page that is safe to redirect to (open-redirect
     * protection). Anything unknown falls back to index.html.
     */
    public static String safeNext(String next) {
        if (next == null) return "index.html";
        String n = next.trim();
        if (n.indexOf('\r') >= 0 || n.indexOf('\n') >= 0) return "index.html";
        for (String a : ALLOWED) {
            if (n.equals(a) || n.startsWith(a + "?")) return n;
        }
        return "index.html";
    }

    public static boolean hasNext(String next) {
        return next != null && !next.trim().isEmpty();
    }
}
