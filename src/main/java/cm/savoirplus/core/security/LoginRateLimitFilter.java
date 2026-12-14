package cm.savoirplus.core.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Bloque temporairement les tentatives répétées sur POST /connexion.
 */
public class LoginRateLimitFilter extends OncePerRequestFilter {

    private final LoginAttemptService loginAttemptService;

    public LoginRateLimitFilter(LoginAttemptService loginAttemptService) {
        this.loginAttemptService = loginAttemptService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        if ("POST".equalsIgnoreCase(request.getMethod()) && "/connexion".equals(request.getServletPath())) {
            String clientKey = request.getRemoteAddr();
            if (loginAttemptService.isBlocked(clientKey)) {
                response.sendRedirect(request.getContextPath() + "/connexion?locked");
                return;
            }
        }
        filterChain.doFilter(request, response);
    }
}
