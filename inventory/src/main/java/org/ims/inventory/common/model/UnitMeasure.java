package org.ims.inventory.common.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.ims.inventory.common.util.Validator;

/**
 * Клас для створення екземпляра одиниці вимірювання в системі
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
    @Column(name = "measure_name", nullable = false, length = 10)
    private String measureName;

    @Size(max = 10)
    @NotBlank
    @Column(name = "measure_symbol", nullable = false, length = 10)
    private String measureSymbol;

    /**
     * Конструктор ініціалізації екземпляра одиниці виміру для товару підприємства
     * @param measureName назва одиниці виміру (наприклад, кілограм)
     * @param measureSymbol символ одиниці виміру (наприклад, кг)
     */
    public UnitMeasure(String measureName, String measureSymbol) {
        Validator.validateString(measureName, "Назва одиниці виміру");
        Validator.validateString(measureSymbol, "Символ одиниці виміру");

        this.measureName = measureName;
        this.measureSymbol = measureSymbol;
    }

    public void updateUnitMeasure(String measureName, String measureSymbol) {
        Validator.validateString(measureName, "Назва одиниці виміру");
        Validator.validateString(measureSymbol, "Символ одиниці виміру");

        if (this.measureName.equalsIgnoreCase(measureName) != this.measureSymbol.equalsIgnoreCase(measureSymbol)) {
            throw new IllegalStateException("Помилка: Назва та символ одиниці виміру не відповідають одне одному.");
        }

        this.measureName = measureName;
        this.measureSymbol = measureSymbol;
    }
}
