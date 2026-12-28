package cm.savoirplus.catalogue.service;

import cm.savoirplus.core.security.CurrentUser;
import org.springframework.stereotype.Service;

/**
 * Règle de visibilité du catalogue (CAT-04), calculée à partir de la session et jamais de l'URL.
 */
@Service
public class VisibilityService {

    private final CurrentUser currentUser;

    public VisibilityService(CurrentUser currentUser) {
        this.currentUser = currentUser;
    }

    public VisibilityScope currentScope() {
        if (currentUser.isAdmin()) {
            return VisibilityScope.all();
        }
        return currentUser.getSchoolClassId()
                .map(VisibilityScope::ofClass)
                .orElseGet(VisibilityScope::none);
    }
}
