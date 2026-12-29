package cm.savoirplus.catalogue.service;

import cm.savoirplus.catalogue.repository.CatalogueFilterRepository;
import cm.savoirplus.catalogue.repository.CatalogueLessonRepository;
import cm.savoirplus.core.web.PageRequests;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.UriComponentsBuilder;

/**
 * Recherche par mots clés avec filtres (CAT-03).
 */
@Service
public class SearchService {

    static final int MAX_QUERY_LENGTH = 100;

    private final CatalogueLessonRepository lessons;
    private final CatalogueFilterRepository filters;
    private final VisibilityService visibility;

    public SearchService(
            CatalogueLessonRepository lessons,
            CatalogueFilterRepository filters,
            VisibilityService visibility) {
        this.lessons = lessons;
        this.filters = filters;
        this.visibility = visibility;
    }

    @Transactional(readOnly = true)
    public SearchPage search(String rawQuery, Long subjectId, Long chapterId, int page) {
        String q = normalize(rawQuery);
        VisibilityScope scope = visibility.currentScope();
        Page<LessonSummary> results = lessons.search(
                scope.allClasses(),
                scope.classId(),
                subjectId == null,
                subjectId == null ? -1L : subjectId,
                chapterId == null,
                chapterId == null ? -1L : chapterId,
                likePattern(q),
                PageRequests.defaultPage(page));
        return new SearchPage(
                q,
                subjectId,
                chapterId,
                filters.subjects(scope.allClasses(), scope.classId()),
                filters.chapters(scope.allClasses(), scope.classId()),
                results,
                baseUrl(q, subjectId, chapterId),
                scope.allClasses());
    }

    private static String normalize(String query) {
        if (query == null) {
            return "";
        }
        String trimmed = query.strip();
        return trimmed.length() > MAX_QUERY_LENGTH ? trimmed.substring(0, MAX_QUERY_LENGTH) : trimmed;
    }

    /** Les caractères % et _ saisis par l'élève sont cherchés tels quels. */
    private static String likePattern(String q) {
        String escaped = q.toLowerCase(Locale.ROOT)
                .replace("!", "!!")
                .replace("%", "!%")
                .replace("_", "!_");
        return "%" + escaped + "%";
    }

    private static String baseUrl(String q, Long subjectId, Long chapterId) {
        UriComponentsBuilder builder = UriComponentsBuilder.fromPath("/recherche");
        Map<String, Object> values = new HashMap<>();
        if (!q.isEmpty()) {
            builder.queryParam("q", "{q}");
            values.put("q", q);
        }
        if (subjectId != null) {
            builder.queryParam("matiereId", "{matiereId}");
            values.put("matiereId", subjectId);
        }
        if (chapterId != null) {
            builder.queryParam("chapitreId", "{chapitreId}");
            values.put("chapitreId", chapterId);
        }
        return builder.encode().buildAndExpand(values).toUriString();
    }
}
