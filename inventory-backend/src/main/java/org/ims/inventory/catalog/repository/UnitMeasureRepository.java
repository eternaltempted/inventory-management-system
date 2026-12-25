package org.ims.inventory.catalog.repository;

import org.ims.inventory.catalog.domain.UnitMeasure;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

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

    /**
     * Здійснює пошук одиниці виміру за будь-яким атрибутом її сутності (запису в базі даних)
     * @param search пошуковий запит (може бути відсутнім)
     * @param pageable параметри сторінки
     * @return результати пошуку одиниць виміру
     */
    @Query(
    """
        SELECT u FROM UnitMeasure u
        WHERE :search IS NULL
            OR CAST(u.id AS string) ILIKE CONCAT('%', :search, '%')
            OR u.measureName ILIKE CONCAT('%', :search, '%')
            OR u.measureSymbol ILIKE CONCAT('%', :search, '%')
    """
    )
    Page<UnitMeasure> findBySearch(String search, Pageable pageable);
}
