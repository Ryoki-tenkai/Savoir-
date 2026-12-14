package cm.savoirplus.core.controller;

import cm.savoirplus.core.security.CurrentUser;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Page d'accueil publique ou redirection vers /accueil pour les utilisateurs connectés.
 */
@Controller
public class HomeController {

    private final CurrentUser currentUser;

    public HomeController(CurrentUser currentUser) {
        this.currentUser = currentUser;
    }

    @GetMapping("/")
    public String home() {
        if (currentUser.isAuthenticated()) {
            return "redirect:/accueil";
        }
        return "core/home";
    }
}
