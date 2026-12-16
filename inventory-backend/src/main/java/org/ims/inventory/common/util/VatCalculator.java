package org.ims.inventory.common.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Допоміжний клас для розрахунку суми товару чи послуги з урахуванням ПДВ
 */
public class  VatCalculator {

    /**
     * Розрахунок суми товару/послуги з урахуванням ПДВ.
     * @param amount сума без ПДВ
     * @param percentage відсоток ПДВ (0%, 7%, 14% або 20%)
     * @return розрахована сума товару з ПДВ
     */
    public static BigDecimal calculate(BigDecimal amount, BigDecimal percentage) {
        BigDecimal vat = amount
                .multiply(percentage)
                .divide(new BigDecimal(100), 2, RoundingMode.HALF_UP);

        return amount.add(vat);
    }
}
