package org.ims.inventory;

import lombok.extern.slf4j.Slf4j;
import org.ims.inventory.user.service.AccountService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;

@Slf4j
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

	@Bean
	CommandLineRunner init(AccountService accountService) {
		return args -> {
			if (accountService.createInitialAdmin() == null) {
				return;
			}

			log.info("Ваш профіль було створено! Будь ласка, скористайтесь паролем: {}", accountService.createInitialAdmin());
		};
	}

}
