package cm.savoirplus.catalogue.service;

import cm.savoirplus.catalogue.repository.CatalogueLessonRepository;
import cm.savoirplus.catalogue.repository.CatalogueTreeRepository;
import cm.savoirplus.core.exception.NotFoundException;
import cm.savoirplus.core.web.PageRequests;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Parcours Système > Cycle > Classe > Matière > Chapitre > Leçons (CAT-02).
 * Un élément inexistant ou interdit donne la même réponse 404.
 */
@Service
@Transactional(readOnly = true)
public class BrowseService {

    private static final String ROOT = "/catalogue";

    private final CatalogueTreeRepository tree;
    private final CatalogueLessonRepository lessons;
    private final VisibilityService visibility;

    public BrowseService(
            CatalogueTreeRepository tree, CatalogueLessonRepository lessons, VisibilityService visibility) {
        this.tree = tree;
        this.lessons = lessons;
        this.visibility = visibility;
    }

    /** ADMIN : les systèmes. Élève : directement les matières de sa classe. */
    public LevelPage root() {
        VisibilityScope scope = visibility.currentScope();
        if (scope.allClasses()) {
            return new LevelPage(null, List.of(rootCrumb()),
                    links(tree.systems(), "/catalogue/systemes/"), "catalogue.browse.empty_systems");
        }
        return new LevelPage(null, List.of(rootCrumb()),
                links(tree.subjects(scope.classId()), "/catalogue/matieres/"), "catalogue.browse.empty_subjects");
    }

    public LevelPage system(long id) {
        requireAdmin();
        NamedItem system = tree.system(id).orElseThrow(BrowseService::notFound);
        List<Crumb> trail = List.of(rootCrumb(), crumb(system.name(), "/catalogue/systemes/" + id));
        return new LevelPage(system.name(), trail,
                links(tree.cycles(id), "/catalogue/cycles/"), "catalogue.browse.empty_cycles");
    }

    public LevelPage cycle(long id) {
        requireAdmin();
        CyclePath path = tree.cyclePath(id).orElseThrow(BrowseService::notFound);
        List<Crumb> trail = List.of(
                rootCrumb(),
                crumb(path.systemName(), "/catalogue/systemes/" + path.systemId()),
                crumb(path.cycleName(), "/catalogue/cycles/" + id));
        return new LevelPage(path.cycleName(), trail,
                links(tree.classes(id), "/catalogue/classes/"), "catalogue.browse.empty_classes");
    }

    public LevelPage schoolClass(long id) {
        ClassPath path = allowedClass(id);
        return new LevelPage(path.className(), classTrail(path),
                links(tree.subjects(id), "/catalogue/matieres/"), "catalogue.browse.empty_subjects");
    }

    public LevelPage subject(long id) {
        SubjectPath subject = tree.subjectPath(id).orElseThrow(BrowseService::notFound);
        List<Crumb> trail = subjectTrail(subject, allowedClass(subject.classId()));
        return new LevelPage(subject.subjectName(), trail,
                links(tree.chapters(id), "/catalogue/chapitres/"), "catalogue.browse.empty_chapters");
    }

    public ChapterPage chapter(long id, int page) {
        ChapterPath chapter = tree.chapterPath(id).orElseThrow(BrowseService::notFound);
        SubjectPath subject = tree.subjectPath(chapter.subjectId()).orElseThrow(BrowseService::notFound);
        List<Crumb> trail = new ArrayList<>(subjectTrail(subject, allowedClass(subject.classId())));
        String url = "/catalogue/chapitres/" + id;
        trail.add(crumb(chapter.chapterTitle(), url));
        VisibilityScope scope = visibility.currentScope();
        return new ChapterPage(chapter.chapterTitle(), trail,
                lessons.findByChapter(scope.allClasses(), scope.classId(), id, PageRequests.defaultPage(page)),
                url);
    }

    private ClassPath allowedClass(long classId) {
        if (!visibility.currentScope().allows(classId)) {
            throw notFound();
        }
        return tree.classPath(classId).orElseThrow(BrowseService::notFound);
    }

    private void requireAdmin() {
        if (!visibility.currentScope().allClasses()) {
            throw notFound();
        }
    }

    /** L'élève n'a pas accès aux niveaux au-dessus de sa classe : ils sont absents de son fil. */
    private List<Crumb> classTrail(ClassPath path) {
        if (!visibility.currentScope().allClasses()) {
            return List.of(rootCrumb());
        }
        return List.of(
                rootCrumb(),
                crumb(path.systemName(), "/catalogue/systemes/" + path.systemId()),
                crumb(path.cycleName(), "/catalogue/cycles/" + path.cycleId()),
                crumb(path.className(), "/catalogue/classes/" + path.classId()));
    }

    private List<Crumb> subjectTrail(SubjectPath subject, ClassPath path) {
        List<Crumb> trail = new ArrayList<>(classTrail(path));
        trail.add(crumb(subject.subjectName(), "/catalogue/matieres/" + subject.subjectId()));
        return trail;
    }

    private static List<CatalogueItem> links(List<NamedItem> items, String prefix) {
        return items.stream()
                .map(item -> new CatalogueItem(item.name(), prefix + item.id()))
                .toList();
    }

    private static Crumb rootCrumb() {
        return new Crumb("menu.catalogue.explore", null, ROOT);
    }

    private static Crumb crumb(String label, String url) {
        return new Crumb(null, label, url);
    }

    private static NotFoundException notFound() {
        return new NotFoundException("Élément du catalogue introuvable");
    }
}
