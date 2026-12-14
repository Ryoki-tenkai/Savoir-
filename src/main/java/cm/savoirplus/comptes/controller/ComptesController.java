package cm.savoirplus.comptes.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Point de branchement vide du module comptes.
 */
@Controller
public class ComptesController {

    @GetMapping({"/comptes", "/inscription"})
    public String index() {
        return "comptes/index";
    }
}
