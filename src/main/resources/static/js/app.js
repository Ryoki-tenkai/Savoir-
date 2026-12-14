/*
 * Script minimal Savoir+ : lecture du jeton CSRF depuis les balises meta
 * pour les futurs appels fetch des modules. Aucune navigation ne dépend de ce fichier.
 */
(function () {
  "use strict";

  function getCsrfHeaders() {
    var tokenMeta = document.querySelector('meta[name="_csrf"]');
    var headerMeta = document.querySelector('meta[name="_csrf_header"]');
    if (!tokenMeta || !headerMeta) {
      return {};
    }
    var headers = {};
    headers[headerMeta.getAttribute("content")] = tokenMeta.getAttribute("content");
    return headers;
  }

  window.SavoirPlus = {
    fetchWithCsrf: function (url, options) {
      var opts = options ? Object.assign({}, options) : {};
      opts.headers = Object.assign({}, getCsrfHeaders(), opts.headers || {});
      return window.fetch(url, opts);
    }
  };
})();
