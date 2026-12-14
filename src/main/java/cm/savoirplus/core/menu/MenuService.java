package cm.savoirplus.core.menu;

import cm.savoirplus.core.model.UserRole;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

/**
 * Agrège et filtre les entrées de menu déclarées par tous les modules selon le rôle courant.
 */
@Service
public class MenuService {

    private final List<MenuProvider> providers;

    public MenuService(List<MenuProvider> providers) {
        this.providers = providers;
    }

    public List<MenuEntry> getEntriesForRole(Optional<UserRole> role, MenuLocation location) {
        return providers.stream()
                .flatMap(provider -> provider.getMenuEntries().stream())
                .filter(entry -> entry.location() == location)
                .filter(entry -> isVisibleForRole(entry, role))
                .sorted(Comparator.comparingInt(MenuEntry::order))
                .toList();
    }

    private boolean isVisibleForRole(MenuEntry entry, Optional<UserRole> role) {
        if (entry.requiredRole() == null) {
            return true;
        }
        return role.map(current -> current == entry.requiredRole()).orElse(false);
    }
}
