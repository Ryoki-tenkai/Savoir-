package cm.savoirplus.catalogue;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cm.savoirplus.core.model.Chapter;
import cm.savoirplus.core.model.LessonStatus;
import cm.savoirplus.core.security.SavoirPlusUserDetails;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class SearchTest {

    @PersistenceContext
    private EntityManager em;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void searchIgnoresCaseAndHidesDraftsAndOtherClasses() throws Exception {
        CatalogueFixtures data = new CatalogueFixtures(em);
        Chapter own = data.chapter();
        Chapter other = data.chapter();
        data.lesson(own, "Fractions simples", LessonStatus.PUBLISHED);
        data.lesson(own, "Fractions brouillon", LessonStatus.DRAFT);
        data.lesson(other, "Fractions ailleurs", LessonStatus.PUBLISHED);
        SavoirPlusUserDetails student = data.student(own.getSubject().getSchoolClass());

        mockMvc.perform(get("/recherche").param("q", "FRACTIONS").with(user(student)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Fractions simples")))
                .andExpect(content().string(not(containsString("Fractions brouillon"))))
                .andExpect(content().string(not(containsString("Fractions ailleurs"))))
                .andExpect(content().string(not(containsString(other.getTitle()))));

        // Forcer l'identifiant d'une autre classe ne montre rien.
        mockMvc.perform(get("/recherche")
                        .param("chapitreId", other.getId().toString())
                        .with(user(student)))
                .andExpect(content().string(not(containsString("Fractions ailleurs"))));
    }

    @Test
    void filtersNarrowResultsAndEmptyResultIsExplained() throws Exception {
        CatalogueFixtures data = new CatalogueFixtures(em);
        Chapter first = data.chapter();
        Chapter second = data.chapter();
        data.lesson(first, "Lecon premiere", LessonStatus.PUBLISHED);
        data.lesson(second, "Lecon seconde", LessonStatus.PUBLISHED);
        SavoirPlusUserDetails admin = data.admin();

        mockMvc.perform(get("/recherche")
                        .param("matiereId", first.getSubject().getId().toString())
                        .with(user(admin)))
                .andExpect(content().string(containsString("Lecon premiere")))
                .andExpect(content().string(not(containsString("Lecon seconde"))));
        mockMvc.perform(get("/recherche").param("q", "%_introuvable").with(user(admin)))
                .andExpect(content().string(containsString("Aucune")));
        mockMvc.perform(get("/recherche").param("page", "abc").param("matiereId", "x").with(user(admin)))
                .andExpect(status().isOk());
    }

    @Test
    void paginationKeepsFilters() throws Exception {
        CatalogueFixtures data = new CatalogueFixtures(em);
        Chapter own = data.chapter();
        for (int i = 1; i <= 13; i++) {
            data.lesson(own, "A&B numero " + i, LessonStatus.PUBLISHED);
        }

        mockMvc.perform(get("/recherche")
                        .param("q", "a&b")
                        .with(user(data.student(own.getSubject().getSchoolClass()))))
                .andExpect(content().string(containsString("/recherche?q=a%26b&amp;page=1")));
    }
}
