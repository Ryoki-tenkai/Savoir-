package cm.savoirplus.lecture.service;

import cm.savoirplus.core.menu.MenuEntry;
import cm.savoirplus.core.menu.MenuLocation;
import cm.savoirplus.core.menu.MenuProvider;
import cm.savoirplus.core.model.UserRole;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Déclare les entrées de menu du module lecture (réservées aux élèves).
 */
@Component
public class LectureMenuProvider implements MenuProvider {

    @Override
    public List<MenuEntry> getMenuEntries() {
        return List.of(
                new MenuEntry("menu.lecture", "/lecture", UserRole.STUDENT, 30, MenuLocation.PRIMARY_NAV, "play"));
    }
}
