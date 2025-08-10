package ma.mostacho.ebank;

import ma.mostacho.ebank.model.Account;
import ma.mostacho.ebank.model.Role;
import ma.mostacho.ebank.model.Transaction;
import ma.mostacho.ebank.model.User;
import ma.mostacho.ebank.repository.AccountRepository;
import ma.mostacho.ebank.repository.RoleRepository;
import ma.mostacho.ebank.repository.TransactionRepository;
import ma.mostacho.ebank.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Set;

@SpringBootApplication
public class EbankApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(EbankApiApplication.class, args);
    }

    @Bean
    CommandLineRunner run(RoleRepository roleRepository, UserRepository userRepository, PasswordEncoder passwordEncoder,
                          AccountRepository accountRepository, TransactionRepository transactionRepository) {
        return args -> {
            // Create roles if they don't exist
            Role roleUser = roleRepository.findByName("ROLE_USER").orElseGet(() -> roleRepository.save(new Role(null, "ROLE_USER")));
            roleRepository.findByName("ROLE_ADMIN").orElseGet(() -> roleRepository.save(new Role(null, "ROLE_ADMIN")));

            // Create a test user if they don't exist
            if (userRepository.findByUsername("testuser").isEmpty()) {
                User testUser = new User("testuser", "testuser@ebank.com", passwordEncoder.encode("password"));
                testUser.setRoles(Set.of(roleUser));
                userRepository.save(testUser);

                // Create accounts for the test user
                Account account1 = new Account(null, "ACC000001", new BigDecimal("5000.00"), "MRU", "SAVINGS", Instant.now(), testUser);
                Account account2 = new Account(null, "ACC000002", new BigDecimal("1250.75"), "MRU", "CHECKING", Instant.now(), testUser);
                accountRepository.save(account1);
                accountRepository.save(account2);

                // Create transactions for the first account
                transactionRepository.save(new Transaction(null, Instant.now().minusSeconds(86400 * 5), new BigDecimal("-150.00"), "DEBIT", "Supermarket Purchase", account1));
                transactionRepository.save(new Transaction(null, Instant.now().minusSeconds(86400 * 3), new BigDecimal("1200.00"), "CREDIT", "Salary Deposit", account1));
                transactionRepository.save(new Transaction(null, Instant.now().minusSeconds(86400 * 1), new BigDecimal("-50.25"), "DEBIT", "Mobile Recharge", account1));

                // Create transactions for the second account
                transactionRepository.save(new Transaction(null, Instant.now().minusSeconds(86400 * 2), new BigDecimal("-250.00"), "DEBIT", "ATM Withdrawal", account2));
            }
        };
    }
}
