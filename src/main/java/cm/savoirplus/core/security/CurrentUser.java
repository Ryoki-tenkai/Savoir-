package cm.savoirplus.core.security;

import cm.savoirplus.core.model.UserRole;
import java.util.Optional;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * Utilitaire pour accéder à l'utilisateur connecté et à sa classe (pour un élève).
 */
@Component("currentUser")
public class CurrentUser {

    private Optional<Authentication> getAuthentication() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            return Optional.empty();
        }
        return Optional.of(auth);
    }

    public Optional<SavoirPlusUserDetails> getPrincipal() {
        return getAuthentication()
                .map(Authentication::getPrincipal)
                .filter(SavoirPlusUserDetails.class::isInstance)
                .map(SavoirPlusUserDetails.class::cast);
    }

    public boolean isAuthenticated() {
        return getAuthentication().isPresent();
    }

    public Optional<Long> getId() {
        return getPrincipal().map(SavoirPlusUserDetails::getId);
    }

    public Optional<String> getDisplayName() {
        return getPrincipal().map(SavoirPlusUserDetails::getDisplayName);
    }

    public Optional<UserRole> getRole() {
        Optional<UserRole> fromDetails = getPrincipal().map(SavoirPlusUserDetails::getRole);
        if (fromDetails.isPresent()) {
            return fromDetails;
        }
        return getAuthentication().flatMap(auth -> auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(authority -> authority.startsWith("ROLE_"))
                .map(authority -> authority.substring("ROLE_".length()))
                .map(this::parseRole)
                .flatMap(Optional::stream)
                .findFirst());
    }

    public Optional<Long> getSchoolClassId() {
        return getPrincipal().map(SavoirPlusUserDetails::getSchoolClassId);
    }

    public Optional<String> getSchoolClassName() {
        return getPrincipal().map(SavoirPlusUserDetails::getSchoolClassName);
    }

    public boolean isAdmin() {
        return getRole().map(role -> role == UserRole.ADMIN).orElse(false);
    }

    public boolean isStudent() {
        return getRole().map(role -> role == UserRole.STUDENT).orElse(false);
    }

    private Optional<UserRole> parseRole(String value) {
        try {
            return Optional.of(UserRole.valueOf(value));
        } catch (IllegalArgumentException ex) {
            return Optional.empty();
        }
    }
}
