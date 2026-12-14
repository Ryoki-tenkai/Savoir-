package cm.savoirplus.core;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cm.savoirplus.core.model.Cycle;
import cm.savoirplus.core.model.EducationSystem;
import cm.savoirplus.core.model.SchoolClass;
import cm.savoirplus.core.model.User;
import cm.savoirplus.core.model.UserRole;
import cm.savoirplus.core.repository.CycleRepository;
import cm.savoirplus.core.repository.EducationSystemRepository;
import cm.savoirplus.core.repository.SchoolClassRepository;
import cm.savoirplus.core.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SecurityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EducationSystemRepository systemRepository;

    @Autowired
    private CycleRepository cycleRepository;

    @Autowired
    private SchoolClassRepository schoolClassRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private SchoolClass testClass;

    @BeforeEach
    void setUpUsers() {
        EducationSystem sys = systemRepository.findByName("Système Test")
                .orElseGet(() -> systemRepository.save(new EducationSystem("Système Test")));
        Cycle cycle = cycleRepository.findByEducationSystemAndName(sys, "Cycle Test")
                .orElseGet(() -> cycleRepository.save(new Cycle("Cycle Test", sys)));
        testClass = schoolClassRepository.findByCycleAndName(cycle, "Sixième Test")
                .orElseGet(() -> schoolClassRepository.save(new SchoolClass("Sixième Test", cycle)));

        if (!userRepository.existsByEmailIgnoreCase("eleve.sec@savoirplus.test")) {
            userRepository.save(new User(
                    "Élève Test",
                    "eleve.sec@savoirplus.test",
                    passwordEncoder.encode("Secret123!"),
                    UserRole.STUDENT,
                    testClass));
        }
        if (!userRepository.existsByEmailIgnoreCase("inactif@savoirplus.test")) {
            User inactive = new User(
                    "Inactif Test",
                    "inactif@savoirplus.test",
                    passwordEncoder.encode("Secret123!"),
                    UserRole.STUDENT,
                    testClass);
            inactive.setActive(false);
            userRepository.save(inactive);
        }
    }

    @Test
    void publicHomeAndHealthAreAccessible() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                .andExpect(header().string("Referrer-Policy", "strict-origin-when-cross-origin"))
                .andExpect(header().exists("Permissions-Policy"))
                .andExpect(header().string("Content-Security-Policy", containsString("default-src 'self'")))
                .andExpect(header().string("Cache-Control", containsString("no-store")));

        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk());
    }

    @Test
    void visitorIsRedirectedToLoginWhenAccessingAdministration() throws Exception {
        mockMvc.perform(get("/administration"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/connexion"));
    }

    @Test
    void studentReceives403OnAdministration() throws Exception {
        mockMvc.perform(get("/administration").with(user("eleve@test").roles("STUDENT")))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminIsAllowedOnAdministration() throws Exception {
        mockMvc.perform(get("/administration").with(user("admin@test").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(header().string("Cache-Control", containsString("private")));
    }

    @Test
    void passwordIsHashedWithBcryptAndInactiveUserIsRejected() throws Exception {
        User saved = userRepository.findByEmailIgnoreCase("eleve.sec@savoirplus.test").orElseThrow();
        assertThat(saved.getPasswordHash()).isNotEqualTo("Secret123!");
        assertThat(saved.getPasswordHash()).startsWith("{bcrypt}");

        mockMvc.perform(post("/connexion")
                        .with(csrf())
                        .param("email", "inactif@savoirplus.test")
                        .param("password", "Secret123!"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/connexion?error"));
    }

    @Test
    void authenticatedStudentRedirectsFromHomeAndResolvesCurrentUser() throws Exception {
        mockMvc.perform(get("/").with(user("eleve.sec@savoirplus.test").roles("STUDENT")))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/accueil"));

        mockMvc.perform(get("/connexion"))
                .andExpect(status().isOk());
    }
}
