package cm.savoirplus.catalogue.service;

import java.util.Locale;

/**
 * Données d'une carte de leçon, chargées en une seule requête.
 */
public record LessonSummary(
        Long id,
        String title,
        String subjectName,
        String chapterTitle,
        String className,
        Integer durationSeconds) {

    public String url() {
        return "/lecture/" + id;
    }

    public String durationText() {
        if (durationSeconds == null) {
            return null;
        }
        return String.format(Locale.ROOT, "%02d:%02d", durationSeconds / 60, durationSeconds % 60);
    }
}
