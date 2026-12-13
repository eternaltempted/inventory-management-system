package org.ims.inventory;

import lombok.extern.slf4j.Slf4j;
import org.ims.inventory.user.service.AccountService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;

import java.util.List;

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

			List<String> userCredentials = accountService.createInitialAdmin();

			if (userCredentials == null) {
				return;
			}


			log.info("""
                    \n
                    -------------------------------------------------------------------
                    					Ваш профіль було створено!
                    	Будь ласка, скористайтесь даними для входу в обліковий запис.
                    
                    	Електронна пошта: {}
                    	Пароль: {}
                    -------------------------------------------------------------------
                    """, userCredentials.getLast(), userCredentials.getFirst());
		};
	}

}
