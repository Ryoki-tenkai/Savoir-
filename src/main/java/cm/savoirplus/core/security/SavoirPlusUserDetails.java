package cm.savoirplus.core.security;

import cm.savoirplus.core.model.User;
import cm.savoirplus.core.model.UserRole;
import java.util.Collection;
import java.util.List;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

/**
 * Représentation Spring Security d'un utilisateur Savoir+.
 */
public class SavoirPlusUserDetails implements UserDetails {

    private final Long id;
    private final String displayName;
    private final String email;
    private final String passwordHash;
    private final UserRole role;
    private final Long schoolClassId;
    private final String schoolClassName;
    private final boolean active;

    public SavoirPlusUserDetails(User user) {
        this.id = user.getId();
        this.displayName = user.getDisplayName();
        this.email = user.getEmail();
        this.passwordHash = user.getPasswordHash();
        this.role = user.getRole();
        this.schoolClassId = user.getSchoolClass() != null ? user.getSchoolClass().getId() : null;
        this.schoolClassName = user.getSchoolClass() != null ? user.getSchoolClass().getName() : null;
        this.active = user.isActive();
    }

    public Long getId() {
        return id;
    }

    public String getDisplayName() {
        return displayName;
    }

    public UserRole getRole() {
        return role;
    }

    public Long getSchoolClassId() {
        return schoolClassId;
    }

    public String getSchoolClassName() {
        return schoolClassName;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    @Override
    public String getPassword() {
        return passwordHash;
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isEnabled() {
        return active;
    }
}
