package cm.savoirplus.catalogue.controller;

import cm.savoirplus.catalogue.service.HomeService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Accueil et catalogue.
 */
@Controller
public class CatalogueController {

    private final HomeService homeService;

    public CatalogueController(HomeService homeService) {
        this.homeService = homeService;
    }

    @GetMapping("/accueil")
    public String home(Model model) {
        model.addAttribute("lessons", homeService.latestLessons());
        model.addAttribute("showClass", homeService.showsAllClasses());
        return "catalogue/accueil";
    }

    @GetMapping("/catalogue")
    public String index() {
        return "catalogue/index";
    }
}
