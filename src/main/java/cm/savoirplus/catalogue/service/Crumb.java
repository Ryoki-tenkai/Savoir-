package cm.savoirplus.catalogue.service;

/**
 * Étape du fil d'Ariane : une clé de message (labelKey) ou un nom venu de la base (label).
 */
public record Crumb(String labelKey, String label, String url) {
}
