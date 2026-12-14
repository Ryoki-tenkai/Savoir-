package cm.savoirplus.lecture.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Point de branchement vide du module lecture.
 */
@Controller
public class LectureController {

    @GetMapping("/lecture")
    public String index() {
        return "lecture/index";
    }
}
