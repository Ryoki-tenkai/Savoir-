package cm.savoirplus.catalogue.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Point de branchement vide du module catalogue.
 */
@Controller
public class CatalogueController {

    @GetMapping({"/catalogue", "/accueil"})
    public String index() {
        return "catalogue/index";
    }
}
