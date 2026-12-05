package org.ims.inventory.common.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.ims.inventory.common.util.Validator;

import java.math.BigDecimal;

@Entity
@Table(name = "vat_rate")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class VatRate {

    @Id
    @Column(name = "vat_percentage", nullable = false, precision = 5, scale = 2)
    private BigDecimal id;

    /**
     * Конструктор ініціалізації ПДВ
     * @param rate відсоток ПДВ
     */
    public VatRate(BigDecimal rate) {
        changeRate(rate);
    }

    /**
     * Зміна відсотка ПДВ для виконання розрахунків
     * @param rate відсоток
     */
    private void changeRate(BigDecimal rate) {
        Validator.validateNumber(rate);
        this.id = rate;
    }

    /**
     * Отримання відсотка ПДВ для виконання розрахунків
     * @return відсоток ПДВ
     */
    public BigDecimal getRate() {
        return this.id;
    }
}