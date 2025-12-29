package ru.kata.spring.boot_security.demo;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;
import ru.kata.spring.boot_security.demo.model.RoleEntity;
import ru.kata.spring.boot_security.demo.model.UserEntity;
import ru.kata.spring.boot_security.demo.repository.RoleRepository;
import ru.kata.spring.boot_security.demo.repository.UserRepository;

import java.util.HashSet;
import java.util.Set;

@SpringBootApplication
public class SpringBootSecurityDemoApplication {

	public static void main(String[] args) {
		SpringApplication.run(SpringBootSecurityDemoApplication.class, args);
	}

	@Bean
	CommandLineRunner init(RoleRepository roleRepository, UserRepository userRepository, PasswordEncoder passwordEncoder) {
		return args -> {
			try {
				System.out.println("=== Starting database initialization ===");

				if (roleRepository.count() == 0) {
					RoleEntity adminRole = new RoleEntity("ROLE_ADMIN");
					RoleEntity userRole = new RoleEntity("ROLE_USER");

					adminRole = roleRepository.save(adminRole);
					userRole = roleRepository.save(userRole);

					System.out.println("✓ Roles created: " + adminRole.getName() + " (ID: " + adminRole.getId() +
							"), " + userRole.getName() + " (ID: " + userRole.getId() + ")");
				} else {
					System.out.println("✓ Roles already exist in database");
				}

				if (userRepository.count() == 0) {

					RoleEntity adminRole = roleRepository.findByName("ROLE_ADMIN");
					RoleEntity userRole = roleRepository.findByName("ROLE_USER");

					if (adminRole == null || userRole == null) {
						throw new RuntimeException("Roles not found in database");
					}

					UserEntity admin = new UserEntity();
					admin.setFirstName("Admin");
					admin.setLastName("Adminov");
					admin.setUsername("admin@mail.ru");
					admin.setPassword(passwordEncoder.encode("admin"));
					admin.setEmail("admin@mail.ru");
					admin.setAge(35);

					Set<RoleEntity> adminRoles = new HashSet<>();
					adminRoles.add(adminRole);
					adminRoles.add(userRole);
					admin.setRoles(adminRoles);

					userRepository.save(admin);
					System.out.println("✓ Admin user created: admin@mail.ru / admin");

					UserEntity user = new UserEntity();
					user.setFirstName("User");
					user.setLastName("Userov");
					user.setUsername("user@mail.ru");
					user.setPassword(passwordEncoder.encode("user"));
					user.setEmail("user@mail.ru");
					user.setAge(30);

					Set<RoleEntity> userRoles = new HashSet<>();
					userRoles.add(userRole);
					user.setRoles(userRoles);

					userRepository.save(user);
					System.out.println("✓ User created: user@mail.ru / user");
				} else {
					System.out.println("✓ Users already exist in database");
				}

				System.out.println("=== Database initialization completed successfully ===");

			} catch (Exception e) {
				System.err.println("✗ Error during initialization: " + e.getMessage());
				e.printStackTrace();

			}
		};
	}
}
