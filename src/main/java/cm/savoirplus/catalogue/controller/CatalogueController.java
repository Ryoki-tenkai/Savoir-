package cm.savoirplus.catalogue.controller;

import cm.savoirplus.catalogue.service.BrowseService;
import cm.savoirplus.catalogue.service.ChapterPage;
import cm.savoirplus.catalogue.service.HomeService;
import cm.savoirplus.catalogue.service.LevelPage;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Accueil et catalogue.
 */
@Controller
public class CatalogueController {

    private final HomeService homeService;

    private final BrowseService browseService;

    public CatalogueController(HomeService homeService, BrowseService browseService) {
        this.homeService = homeService;
        this.browseService = browseService;
    }

    @GetMapping("/accueil")
    public String home(Model model) {
        model.addAttribute("lessons", homeService.latestLessons());
        model.addAttribute("showClass", homeService.showsAllClasses());
        return "catalogue/accueil";
    }

    @GetMapping("/catalogue")
    public String root(Model model) {
        return level(model, browseService.root());
    }

    // Identifiants limités à des chiffres : une URL fantaisiste donne 404 et non 500.
    @GetMapping("/catalogue/systemes/{id:\\d{1,18}}")
    public String system(@PathVariable long id, Model model) {
        return level(model, browseService.system(id));
    }

    @GetMapping("/catalogue/cycles/{id:\\d{1,18}}")
    public String cycle(@PathVariable long id, Model model) {
        return level(model, browseService.cycle(id));
    }

    @GetMapping("/catalogue/classes/{id:\\d{1,18}}")
    public String schoolClass(@PathVariable long id, Model model) {
        return level(model, browseService.schoolClass(id));
    }

    @GetMapping("/catalogue/matieres/{id:\\d{1,18}}")
    public String subject(@PathVariable long id, Model model) {
        return level(model, browseService.subject(id));
    }

    @GetMapping("/catalogue/chapitres/{id:\\d{1,18}}")
    public String chapter(
            @PathVariable long id,
            @RequestParam(required = false) String page,
            Model model) {
        ChapterPage chapterPage = browseService.chapter(id, pageNumber(page));
        model.addAttribute("view", chapterPage);
        return "catalogue/chapter";
    }

    private String level(Model model, LevelPage levelPage) {
        model.addAttribute("view", levelPage);
        return "catalogue/level";
    }

    private static int pageNumber(String page) {
        return page != null && page.matches("\\d{1,4}") ? Integer.parseInt(page) : 0;
    }
}
