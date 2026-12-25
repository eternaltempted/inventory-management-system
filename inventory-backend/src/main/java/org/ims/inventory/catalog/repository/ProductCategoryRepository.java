package org.ims.inventory.catalog.repository;

import org.ims.inventory.catalog.domain.ProductCategory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.nio.channels.FileChannel;
import java.util.Optional;

/**
 * Інтерфейс, що надає доступ до категорій товарів підприємства для операцій читання, збереження, редагування та видалення.
 */
public interface ProductCategoryRepository extends JpaRepository<ProductCategory, Short> {

    /**
     * Здійснює пошук за назвою категорії товару.
     * @param title назва категорії товару
     * @return <code>Optional</code>, що свідчить про те, що запис може бути відсутнім у базі даних
     */
    Optional<ProductCategory> findByTitle(String title);

    /**
     * Здійснює пошук категорії товарів за будь-яким атрибутом її сутності (запису в базі даних)
     * @param search пошуковий запит (може бути відсутнім)
     * @param pageable параметри сторінки
     * @return результати пошуку категорії товарів
     */
    @Query(
    """
    SELECT c FROM ProductCategory c
    WHERE :search IS NULL
        OR CAST(c.id AS string) ILIKE CONCAT('%', :search, '%')
        OR c.title ILIKE CONCAT('%', :search, '%')
        OR CAST(c.createdAt AS string) ILIKE CONCAT('%', :search, '%')
    """
    )
    Page<ProductCategory> findBySearch(String search, Pageable pageable);
}
