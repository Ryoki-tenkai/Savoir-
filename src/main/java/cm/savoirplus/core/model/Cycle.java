package cm.savoirplus.core.model;

import cm.savoirplus.core.audit.AuditedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Représente un cycle d'enseignement rattaché à un système éducatif.
 */
@Entity
@Table(name = "cycle")
public class Cycle extends AuditedEntity {

    @Column(nullable = false, length = 120)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "education_system_id", nullable = false)
    private EducationSystem educationSystem;

    protected Cycle() {
    }

    public Cycle(String name, EducationSystem educationSystem) {
        this.name = name;
        this.educationSystem = educationSystem;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public EducationSystem getEducationSystem() {
        return educationSystem;
    }

    public void setEducationSystem(EducationSystem educationSystem) {
        this.educationSystem = educationSystem;
    }
}
