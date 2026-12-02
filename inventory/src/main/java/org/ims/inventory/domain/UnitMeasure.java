package org.ims.inventory.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

/**
 * Клас для створення екземпляра одиниці вимірювання в системі
 */
@Entity
@Table(name = "unit_measure")
@Getter @Setter
public class UnitMeasure {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    @Setter(AccessLevel.NONE)
    private Short id;

    @Size(max = 10)
    @NotNull @NotBlank
    @Column(name = "measure_name", nullable = false, length = 10)
    private String measureName;

    @Size(max = 10)
    @NotNull @NotBlank
    @Column(name = "measure_symbol", nullable = false, length = 10)
    private String measureSymbol;
}
