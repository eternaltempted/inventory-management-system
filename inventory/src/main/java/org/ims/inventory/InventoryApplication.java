package org.ims.inventory;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class InventoryApplication {
	/**
	 * Головний метод завантаження серверного вебзастосунку (SpringApplication)
	 * @param args аргументи, що передаються в параметрах методу
	 */
	public static void main(String[] args) {
		SpringApplication.run(InventoryApplication.class, args);
	}
}
