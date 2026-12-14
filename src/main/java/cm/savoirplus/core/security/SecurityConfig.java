package cm.savoirplus.core.security;

import cm.savoirplus.core.media.VideoSourcePolicy;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.http.HttpHeaders;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer.FrameOptionsConfig;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.context.SecurityContextHolderFilter;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter.ReferrerPolicy;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Configuration centralisée de la sécurité Spring Security.
 */
@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    private static final List<String> STATIC_PREFIXES = List.of("/css/", "/js/", "/icons/", "/vendor/");

    @Bean
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            Environment environment,
            VideoSourcePolicy videoSourcePolicy,
            LoginAttemptService loginAttemptService)
            throws Exception {
        boolean isDev = environment.acceptsProfiles(Profiles.of("dev"));
        String csp = buildStrictCsp(videoSourcePolicy);

        http.authorizeHttpRequests(auth -> {
            auth.requestMatchers(
                            "/",
                            "/connexion",
                            "/inscription",
                            "/css/**",
                            "/js/**",
                            "/icons/**",
                            "/vendor/**",
                            "/error",
                            "/error/**",
                            "/acces-refuse",
                            "/actuator/health")
                    .permitAll();
            if (isDev) {
                auth.requestMatchers("/h2-console/**", "/styleguide").permitAll();
            }
            auth.requestMatchers("/administration/**").hasRole("ADMIN");
            auth.anyRequest().authenticated();
        });

        http.formLogin(form -> form
                .loginPage("/connexion")
                .loginProcessingUrl("/connexion")
                .usernameParameter("email")
                .passwordParameter("password")
                .defaultSuccessUrl("/accueil", true)
                .failureHandler((request, response, exception) -> {
                    loginAttemptService.recordFailure(request.getRemoteAddr());
                    response.sendRedirect(request.getContextPath() + "/connexion?error");
                })
                .successHandler((request, response, authentication) -> {
                    loginAttemptService.recordSuccess(request.getRemoteAddr());
                    response.sendRedirect(request.getContextPath() + "/accueil");
                })
                .permitAll());

        http.logout(logout -> logout
                .logoutUrl("/deconnexion")
                .logoutSuccessUrl("/connexion?logout")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID"));

        http.exceptionHandling(ex -> ex.accessDeniedHandler((request, response, accessDeniedException) -> {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            request.getRequestDispatcher("/acces-refuse").forward(request, response);
        }));

        if (isDev) {
            http.csrf(csrf -> csrf.ignoringRequestMatchers("/h2-console/**"));
        }

        http.headers(headers -> {
            // Désactive le cache générique pour préserver le cache long sur les ressources statiques ;
            // le filtre ci-dessous impose Cache-Control: private, no-store sur toutes les pages HTML.
            headers.cacheControl(cache -> cache.disable());
            if (isDev) {
                headers.frameOptions(FrameOptionsConfig::sameOrigin);
            } else {
                headers.frameOptions(FrameOptionsConfig::deny);
            }
            headers.referrerPolicy(ref -> ref.policy(ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN));
            headers.permissionsPolicyHeader(perm -> perm.policy("camera=(), microphone=(), geolocation=(), payment=()"));
            headers.contentSecurityPolicy(policy -> policy.policyDirectives(csp));
        });

        http.addFilterBefore(new LoginRateLimitFilter(loginAttemptService), UsernamePasswordAuthenticationFilter.class);
        http.addFilterAfter(new DynamicNoCacheFilter(), SecurityContextHolderFilter.class);

        return http.build();
    }

    private String buildStrictCsp(VideoSourcePolicy videoSourcePolicy) {
        StringBuilder frameSrc = new StringBuilder("'self'");
        for (String origin : videoSourcePolicy.getAllowedEmbedOriginsForCsp()) {
            frameSrc.append(' ').append(origin);
        }
        return "default-src 'self'; "
                + "script-src 'self'; "
                + "style-src 'self'; "
                + "img-src 'self' data:; "
                + "font-src 'self'; "
                + "object-src 'none'; "
                + "base-uri 'self'; "
                + "form-action 'self'; "
                + "frame-ancestors 'none'; "
                + "frame-src " + frameSrc;
    }

    /**
     * Empêche la mise en cache publique des pages HTML tout en laissant le cache long sur les statiques.
     */
    private static final class DynamicNoCacheFilter extends OncePerRequestFilter {

        @Override
        protected void doFilterInternal(
                HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
                throws ServletException, IOException {
            String path = request.getServletPath();
            boolean isStatic = STATIC_PREFIXES.stream().anyMatch(path::startsWith);
            if (!isStatic) {
                response.setHeader(HttpHeaders.CACHE_CONTROL, "private, no-store, max-age=0");
                response.setHeader(HttpHeaders.PRAGMA, "no-cache");
            }
            filterChain.doFilter(request, response);
        }
    }
}
