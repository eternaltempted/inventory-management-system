package org.ims.inventory.common.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Клас сутності відсотка ПДВ у базі даних застосунку.
 */
@Entity
@Table(name = "vat_rate")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
public class VatRate {

    @Id
    @PositiveOrZero(message = "Відсоток ПДВ не може бути нижчим за нуль.")
    @Column(name = "vat_percentage", nullable = false, precision = 5, scale = 2)
    private BigDecimal rate;

    /**
     * Конструктор ініціалізації екземпляра відсотка ПДВ в системі.
     * @param rate відсоток ПДВ
     */
    public VatRate(BigDecimal rate) {
        this.rate = rate;
    }
}