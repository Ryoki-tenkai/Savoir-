package cm.savoirplus.core.menu;

import java.util.List;

/**
 * Contrat implémenté par chaque module pour déclarer ses liens de menu
 * sans modifier les gabarits partagés.
 */
public interface MenuProvider {

    List<MenuEntry> getMenuEntries();
}
