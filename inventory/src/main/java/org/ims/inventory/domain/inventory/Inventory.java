package org.ims.inventory.domain.inventory;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.ims.inventory.util.Validator;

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
        Validator.validateObject(batch, "Партія");

        Inventory inv = new Inventory();
        inv.batch = batch;
        inv.qty = BigDecimal.ZERO;

        return inv;
    }

    /**
     * Метод для збільшення кількості товарів в конкретній партії, забороняючи негативні значення та значення null для інвентарю.
     * @param amount кількість товару, на яку потрібно збільшити складські залишки
     */
    public void increaseQty(BigDecimal amount) {
        Validator.validateDigit(amount);
        this.qty = this.qty.add(amount);
    }

    /**
     * Метод для зменшення кількості товарів в конкретній партії, забороняючи негативні значення та значення null для інвентарю.
     * Додатково, метод забороняє встановлювати кількість товару нижчою за нуль.
     * @param amount кількість товару, на яку потрібно зменшити складські залишки
     */
    public void decreaseQty(BigDecimal amount) {
        Validator.validateDigit(amount);
        BigDecimal qty = this.qty.subtract(amount);

        if (qty.signum() < 0) {
            throw new IllegalArgumentException
                    ("Помилка: Кількість товарів не може бути перевищувати наявний складський залишок товарів.");
        }

        this.qty = qty;
    }
}
