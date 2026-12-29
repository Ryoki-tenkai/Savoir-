package cm.savoirplus.catalogue.controller;

import cm.savoirplus.catalogue.service.SearchService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Recherche en GET. Les paramètres mal formés sont ignorés au lieu de provoquer une erreur.
 */
@Controller
public class SearchController {

    private final SearchService searchService;

    public SearchController(SearchService searchService) {
        this.searchService = searchService;
    }

    @GetMapping("/recherche")
    public String search(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String matiereId,
            @RequestParam(required = false) String chapitreId,
            @RequestParam(required = false) String page,
            Model model) {
        int pageNumber = page != null && page.matches("\\d{1,4}") ? Integer.parseInt(page) : 0;
        model.addAttribute("view",
                searchService.search(q, parseId(matiereId), parseId(chapitreId), pageNumber));
        return "catalogue/search";
    }

    private static Long parseId(String value) {
        return value != null && value.matches("\\d{1,18}") ? Long.valueOf(value) : null;
    }
}
