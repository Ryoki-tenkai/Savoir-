package cm.savoirplus.catalogue.service;

import java.util.List;
import org.springframework.data.domain.Page;

/** Leçons d'un chapitre avec le fil d'Ariane. */
public record ChapterPage(String title, List<Crumb> trail, Page<LessonSummary> lessons, String baseUrl) {
}
