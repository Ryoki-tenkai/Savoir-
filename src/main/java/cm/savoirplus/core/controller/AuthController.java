package cm.savoirplus.core.controller;

import cm.savoirplus.core.security.CurrentUser;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Contrôleur temporaire d'authentification et de page d'accès refusé.
 * Le module comptes remplacera la connexion et l'inscription.
 */
@Controller
public class AuthController {

    private final CurrentUser currentUser;

    public AuthController(CurrentUser currentUser) {
        this.currentUser = currentUser;
    }

    @GetMapping("/connexion")
    public String login() {
        if (currentUser.isAuthenticated()) {
            return "redirect:/accueil";
        }
        return "core/login";
    }

    @RequestMapping("/acces-refuse")
    public String accessDenied(HttpServletResponse response) {
        response.setStatus(HttpStatus.FORBIDDEN.value());
        return "error/403";
    }
}
