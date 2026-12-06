package org.ims.inventory.common.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.ims.inventory.common.util.Validator;

import java.math.BigDecimal;

@Entity
@Table(name = "vat_rate")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
public class VatRate {

    @Id
    @Column(name = "vat_percentage", nullable = false, precision = 5, scale = 2)
    private BigDecimal rate;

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
        this.rate = rate;
    }
}