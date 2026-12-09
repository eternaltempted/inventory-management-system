package org.ims.inventory.catalog.repository;

import org.ims.inventory.catalog.domain.UnitMeasure;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Інтерфейс, що надає доступ до одиниць виміру товарів підприємства для операцій читання, збереження, редагування та видалення.
 */
public interface UnitMeasureRepository extends JpaRepository<UnitMeasure, Short> {
    /**
     * Здійснює пошук одиниць виміру та перевіряє існування запису в таблиці бази даних
     * @param measureName назва одиниці виміру
     * @param measureSymbol символ одиниці виміру
     * @return <code>true</code>, якщо одиниця виміру існує, інакше <code>false</code>
     */
    boolean existsByMeasureNameOrMeasureSymbol(String measureName, String measureSymbol);
}
