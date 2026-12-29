package cm.savoirplus.catalogue.service;

import java.util.List;
import org.springframework.data.domain.Page;

/** Tout ce que la page de recherche affiche. baseUrl conserve les filtres pour la pagination. */
public record SearchPage(
        String q,
        Long subjectId,
        Long chapterId,
        List<FilterOption> subjects,
        List<FilterOption> chapters,
        Page<LessonSummary> results,
        String baseUrl,
        boolean showClass) {
}
