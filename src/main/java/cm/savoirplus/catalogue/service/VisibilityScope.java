package cm.savoirplus.catalogue.service;

/**
 * Périmètre visible par l'utilisateur connecté : toutes les classes (ADMIN) ou une seule.
 * L'identifiant -1 ne correspond à aucune classe : en cas de doute, rien n'est visible.
 */
public record VisibilityScope(boolean allClasses, long classId) {

    private static final long NO_CLASS = -1L;

    public static VisibilityScope all() {
        return new VisibilityScope(true, NO_CLASS);
    }

    public static VisibilityScope ofClass(long classId) {
        return new VisibilityScope(false, classId);
    }

    public static VisibilityScope none() {
        return new VisibilityScope(false, NO_CLASS);
    }

    public boolean allows(Long otherClassId) {
        return allClasses || (otherClassId != null && otherClassId == classId);
    }
}
