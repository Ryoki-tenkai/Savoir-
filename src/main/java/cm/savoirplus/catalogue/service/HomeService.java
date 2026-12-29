package cm.savoirplus.catalogue.service;

import cm.savoirplus.catalogue.repository.CatalogueLessonRepository;
import cm.savoirplus.core.web.PageRequests;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Nouveautés de la page d'accueil (CAT-01).
 */
@Service
public class HomeService {

    private static final int LATEST_COUNT = 10;

    private final CatalogueLessonRepository lessons;
    private final VisibilityService visibility;

    public HomeService(CatalogueLessonRepository lessons, VisibilityService visibility) {
        this.lessons = lessons;
        this.visibility = visibility;
    }

    @Transactional(readOnly = true)
    public List<LessonSummary> latestLessons() {
        VisibilityScope scope = visibility.currentScope();
        return lessons.findLatest(scope.allClasses(), scope.classId(), PageRequests.of(0, LATEST_COUNT));
    }

    /** Vrai pour l'ADMIN : les cartes précisent alors la classe de chaque leçon. */
    public boolean showsAllClasses() {
        return visibility.currentScope().allClasses();
    }
}
