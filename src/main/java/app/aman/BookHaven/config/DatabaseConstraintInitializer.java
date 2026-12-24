package app.aman.BookHaven.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.core.annotation.Order;

@Component
@Order(1)
@RequiredArgsConstructor
public class DatabaseConstraintInitializer implements CommandLineRunner {

    private final JdbcTemplate jdbcTemplate;

    @Override
    public void run(String... args) {
        jdbcTemplate.execute("ALTER TABLE user_roles DROP CONSTRAINT IF EXISTS user_roles_roles_check");
        jdbcTemplate.execute(
                "ALTER TABLE user_roles ADD CONSTRAINT user_roles_roles_check " +
                "CHECK (roles IN ('GUEST', 'HOTEL_OWNER', 'HOTEL_MANAGER'))"
        );
    }
}
