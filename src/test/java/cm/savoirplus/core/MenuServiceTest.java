package cm.savoirplus.core;

import static org.assertj.core.api.Assertions.assertThat;

import cm.savoirplus.core.menu.MenuEntry;
import cm.savoirplus.core.menu.MenuLocation;
import cm.savoirplus.core.menu.MenuService;
import cm.savoirplus.core.model.UserRole;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class MenuServiceTest {

    @Autowired
    private MenuService menuService;

    @Test
    void filtersMenuEntriesByUserRole() {
        List<MenuEntry> studentEntries = menuService.getEntriesForRole(Optional.of(UserRole.STUDENT), MenuLocation.PRIMARY_NAV);
        assertThat(studentEntries).extracting(MenuEntry::url)
                .contains("/accueil", "/catalogue", "/lecture")
                .doesNotContain("/administration");

        List<MenuEntry> adminEntries = menuService.getEntriesForRole(Optional.of(UserRole.ADMIN), MenuLocation.PRIMARY_NAV);
        assertThat(adminEntries).extracting(MenuEntry::url)
                .contains("/accueil", "/catalogue", "/administration")
                .doesNotContain("/lecture");
    }
}
