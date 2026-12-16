package org.ims.inventory.catalog.repository;

import org.ims.inventory.catalog.domain.ProductCategory;
import org.springframework.data.jpa.repository.JpaRepository;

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
}
