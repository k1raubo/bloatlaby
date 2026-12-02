(() => {
    const parameters = new URLSearchParams(location.search);
    if (parameters.has("code") && parameters.has("state")) {
        history.replaceState(null, "", document.querySelector('meta[name="page-url"]').content);
    }
})();
