package cm.savoirplus.administration.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Point de branchement vide du module administration.
 */
@Controller
@PreAuthorize("hasRole('ADMIN')")
public class AdministrationController {

    @GetMapping("/administration")
    public String index() {
        return "administration/index";
    }
}
