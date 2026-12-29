package cm.savoirplus.catalogue.service;

import java.util.List;

/**
 * Contenu d'un niveau : title est nul à la racine, le titre vient alors de messages.properties.
 */
public record LevelPage(String title, List<Crumb> trail, List<CatalogueItem> items, String emptyKey) {
}
