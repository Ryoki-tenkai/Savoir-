package cm.savoirplus.core.web;

import cm.savoirplus.core.menu.MenuEntry;
import cm.savoirplus.core.menu.MenuLocation;
import cm.savoirplus.core.menu.MenuService;
import cm.savoirplus.core.model.UserRole;
import cm.savoirplus.core.security.CurrentUser;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Optional;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Injecte les données communes de navigation et d'utilisateur dans les gabarits.
 */
@ControllerAdvice
public class GlobalModelAttributes {

    private final MenuService menuService;
    private final CurrentUser currentUser;
    private final Environment environment;

    public GlobalModelAttributes(MenuService menuService, CurrentUser currentUser, Environment environment) {
        this.menuService = menuService;
        this.currentUser = currentUser;
        this.environment = environment;
    }

    @ModelAttribute("primaryMenu")
    public List<MenuEntry> primaryMenu() {
        Optional<UserRole> role = currentUser.getRole();
        if (role.isEmpty()) {
            return List.of();
        }
        return menuService.getEntriesForRole(role, MenuLocation.PRIMARY_NAV);
    }

    @ModelAttribute("userMenu")
    public List<MenuEntry> userMenu() {
        Optional<UserRole> role = currentUser.getRole();
        if (role.isEmpty()) {
            return List.of();
        }
        return menuService.getEntriesForRole(role, MenuLocation.USER_MENU);
    }

    @ModelAttribute("adminMenu")
    public List<MenuEntry> adminMenu() {
        Optional<UserRole> role = currentUser.getRole();
        if (role.isEmpty()) {
            return List.of();
        }
        return menuService.getEntriesForRole(role, MenuLocation.ADMIN_NAV);
    }

    @ModelAttribute("currentUser")
    public CurrentUser currentUser() {
        return currentUser;
    }

    @ModelAttribute("currentPath")
    public String currentPath(HttpServletRequest request) {
        return request.getRequestURI();
    }

    @ModelAttribute("isDevProfile")
    public boolean isDevProfile() {
        return environment.acceptsProfiles(Profiles.of("dev"));
    }
}
