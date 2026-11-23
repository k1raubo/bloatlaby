/**
 * After logging in the browser shows the address with the parameters of the OpenID callback. The authorization code is
 * no longer needed, so the address is replaced with the one of the originally requested page.
 */
(() => {
    const parameters = new URLSearchParams(location.search);
    if (parameters.has("code") && parameters.has("state")) {
        history.replaceState(null, "", document.querySelector('meta[name="page-url"]').content);
    }
})();
