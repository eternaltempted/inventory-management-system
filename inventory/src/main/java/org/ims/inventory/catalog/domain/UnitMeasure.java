package org.ims.inventory.catalog.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Клас для створення екземпляра одиниці вимірювання в системі.
 */
@Entity
@Table(name = "unit_measure")
@Getter @NoArgsConstructor(access = AccessLevel.PROTECTED)
public class UnitMeasure {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Short id;

    @Size(max = 10)
    @NotBlank
    @Pattern(regexp = "[А-Яа-яІіЇїЄҐґ]+")
    @Column(name = "measure_name", nullable = false, length = 10)
    private String measureName;

    @Size(max = 10)
    @NotBlank
    @Pattern(regexp = "[А-Яа-яІіЇїЄҐґ.]+")
    @Column(name = "measure_symbol", nullable = false, length = 10)
    private String measureSymbol;

    /**
     * Конструктор ініціалізації екземпляра одиниці виміру для товару підприємства.
     * @param measureName назва одиниці виміру (наприклад, кілограм)
     * @param measureSymbol символ одиниці виміру (наприклад, кг)
     */
    public UnitMeasure(String measureName, String measureSymbol) {
        this.measureName = measureName;
        this.measureSymbol = measureSymbol;
    }

    /**
     * Оновлення інформації наявної одиниці виміру.
     * @param measureName назва одиниці виміру (наприклад, кілограм)
     * @param measureSymbol символ одиниці виміру (наприклад, кг)
     */
    public void updateUnitMeasure(String measureName, String measureSymbol) {
        this.measureName = measureName;
        this.measureSymbol = measureSymbol;
    }
}
