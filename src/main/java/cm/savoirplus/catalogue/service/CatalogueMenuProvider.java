package cm.savoirplus.catalogue.service;

import cm.savoirplus.core.menu.MenuEntry;
import cm.savoirplus.core.menu.MenuLocation;
import cm.savoirplus.core.menu.MenuProvider;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Déclare les entrées de menu du module catalogue.
 */
@Component
public class CatalogueMenuProvider implements MenuProvider {

    @Override
    public List<MenuEntry> getMenuEntries() {
        return List.of(
                new MenuEntry("menu.catalogue.accueil", "/accueil", null, 10, MenuLocation.PRIMARY_NAV, "home"),
                new MenuEntry("menu.catalogue.explore", "/catalogue", null, 20, MenuLocation.PRIMARY_NAV, "book"),
                new MenuEntry("menu.catalogue.search", "/recherche", null, 25, MenuLocation.PRIMARY_NAV, "compass"));
    }
}
