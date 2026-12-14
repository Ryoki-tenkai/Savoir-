package cm.savoirplus.core.model;

import cm.savoirplus.core.audit.AuditedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

/**
 * Représente un sous-système éducatif (francophone ou anglophone).
 */
@Entity
@Table(name = "education_system")
public class EducationSystem extends AuditedEntity {

    @Column(nullable = false, unique = true, length = 120)
    private String name;

    protected EducationSystem() {
    }

    public EducationSystem(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
