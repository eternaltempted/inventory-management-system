package org.ims.inventory.inventory.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Клас, що використовується для створення конкретного екземпляра продукту,
 * що наразі доступно на підприємстві.
 * (зазначаючи партію товару та кількість конкретного товару в одній партії)
 */
@Entity
@Table(name = "inventory")
@Getter @NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Inventory {

    @Id
    @Column(name="batch_id",nullable = false)
    private Long batchId;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name="batch_id",nullable = false)
    private ProductBatch batch;

    @NotNull
    @PositiveOrZero
    @Column(name = "qty", precision = 12, scale = 3, nullable = false)
    private BigDecimal qty;

    /**
     * Метод для централізованого створення конкретної партії без необхідності ініціалізації полів напряму.
     * Передбачається контроль конкретної партії на її коректність.
     * @param batch конкретна партія товару, що реєструється в системі
     * @return готовий екземпляр інвентарю з визначеною партією для його заповнення
     */
    public static Inventory forBatch(ProductBatch batch) {
        Inventory inv = new Inventory();
        inv.batch = batch;
        inv.qty = BigDecimal.ZERO;

        return inv;
    }

    /**
     * Метод для збільшення кількості товарів в конкретній партії
     * @param amount кількість товару, на яку потрібно збільшити складські залишки
     */
    public void increaseQty(BigDecimal amount) {
        this.qty = this.qty.add(amount);
    }

    /**
     * Зменшення кількості товарів конкретної партії
     * @param amount кількість товару, на які потрібно зменшити складські залишки
     */
    public void decreaseQty(BigDecimal amount) {
        this.qty = this.qty.subtract(amount);
    }
}
