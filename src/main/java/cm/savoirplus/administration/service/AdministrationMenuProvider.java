package cm.savoirplus.administration.service;

import cm.savoirplus.core.menu.MenuEntry;
import cm.savoirplus.core.menu.MenuLocation;
import cm.savoirplus.core.menu.MenuProvider;
import cm.savoirplus.core.model.UserRole;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Déclare les entrées de menu du module administration (réservées aux administrateurs).
 */
@Component
public class AdministrationMenuProvider implements MenuProvider {

    @Override
    public List<MenuEntry> getMenuEntries() {
        return List.of(
                new MenuEntry("menu.administration", "/administration", UserRole.ADMIN, 50, MenuLocation.PRIMARY_NAV, "settings"),
                new MenuEntry("menu.administration.dashboard", "/administration", UserRole.ADMIN, 10, MenuLocation.ADMIN_NAV, "settings"));
    }
}
