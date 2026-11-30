package my.edu.mckl.finalassignment.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Represents a coffee grind style option (e.g., Whole Bean, Espresso, Pour Over, French Press).
 */
@Entity
@Table(name = "grind_option")
public class GrindOption {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "grind_id")
    private Long grindId;

    @NotBlank(message = "Grind option name is required")
    @Size(max = 100, message = "Grind option name must not exceed 100 characters")
    @Column(name = "name", nullable = false, unique = true, length = 100)
    private String name;

    public GrindOption() {
    }

    public GrindOption(String name) {
        this.name = name;
    }

    public Long getGrindId() {
        return grindId;
    }

    public void setGrindId(Long grindId) {
        this.grindId = grindId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
