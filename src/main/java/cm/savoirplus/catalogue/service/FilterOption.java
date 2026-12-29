package cm.savoirplus.catalogue.service;

/** Choix d'une liste de filtres : le parent et la classe distinguent les homonymes. */
public record FilterOption(Long id, String name, String parentName, String className) {
}
