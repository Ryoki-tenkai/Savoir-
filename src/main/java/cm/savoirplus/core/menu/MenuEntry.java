package cm.savoirplus.core.menu;

import cm.savoirplus.core.model.UserRole;

/**
 * Entrée de navigation déclarée par un module.
 * Un rôle requis nul signifie que l'entrée est accessible à tout utilisateur connecté
 * (ou public si aucune restriction n'est imposée sur l'URL).
 */
public record MenuEntry(
        String labelKey,
        String url,
        UserRole requiredRole,
        int order,
        MenuLocation location,
        String iconId) {

    public MenuEntry(String labelKey, String url, UserRole requiredRole, int order, MenuLocation location) {
        this(labelKey, url, requiredRole, order, location, "compass");
    }
}
