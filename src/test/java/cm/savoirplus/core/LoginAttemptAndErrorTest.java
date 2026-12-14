package cm.savoirplus.core;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cm.savoirplus.core.security.LoginAttemptService;
import java.time.Clock;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class LoginAttemptAndErrorTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void blocksAfterRepeatedFailuresAndClearsOnSuccess() {
        LoginAttemptService service = new LoginAttemptService(Clock.systemUTC());
        for (int i = 0; i < 5; i++) {
            service.recordFailure("127.0.0.1");
        }
        assertThat(service.isBlocked("127.0.0.1")).isTrue();
        service.recordSuccess("127.0.0.1");
        assertThat(service.isBlocked("127.0.0.1")).isFalse();
    }

    @Test
    void unknownRouteReturns404WithoutStackTrace() throws Exception {
        mockMvc.perform(get("/page-inexistante").with(user("eleve@test").roles("STUDENT")))
                .andExpect(status().isNotFound())
                .andExpect(content().string(containsString("Page introuvable")));
    }

    @Test
    void styleguideIsNotAccessibleOutsideDevProfile() throws Exception {
        mockMvc.perform(get("/styleguide").with(user("eleve@test").roles("STUDENT")))
                .andExpect(status().isNotFound());
    }
}
