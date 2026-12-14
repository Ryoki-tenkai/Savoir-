package cm.savoirplus.comptes.service;

import cm.savoirplus.core.menu.MenuEntry;
import cm.savoirplus.core.menu.MenuLocation;
import cm.savoirplus.core.menu.MenuProvider;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Déclare les entrées de menu du module comptes.
 */
@Component
public class ComptesMenuProvider implements MenuProvider {

    @Override
    public List<MenuEntry> getMenuEntries() {
        return List.of(
                new MenuEntry("menu.comptes.profile", "/comptes", null, 40, MenuLocation.USER_MENU, "user"));
    }
}
