package cm.savoirplus.core.controller;

import java.util.List;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Page de démonstration des composants et états visuels, active uniquement en profil dev.
 */
@Controller
@Profile("dev")
public class StyleguideController {

    @GetMapping("/styleguide")
    public String styleguide(Model model) {
        model.addAttribute("sampleTrail", List.of(
                new BreadcrumbStep("menu.catalogue.accueil", "/accueil"),
                new BreadcrumbStep("menu.catalogue.explore", "/catalogue"),
                new BreadcrumbStep("core.styleguide.lesson_sample_subject", "/styleguide")));
        return "core/styleguide";
    }

    public record BreadcrumbStep(String labelKey, String url) {
    }
}
