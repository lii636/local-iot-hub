package manager.infrastructure.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.stereotype.Service;

@Service
public class AdminUserDetailsService extends InMemoryUserDetailsManager {

    public AdminUserDetailsService(
            @Value("${app.admin.username}") String username,
            @Value("${app.admin.password}") String password) {
        super(admin(username, password));
    }

    private static UserDetails admin(String username, String password) {
        if (username == null || username.isBlank()) {
            throw new IllegalStateException("app.admin.username (ADMIN_USERNAME) must be set");
        }
        if (password == null || password.isBlank()) {
            throw new IllegalStateException("app.admin.password (ADMIN_PASSWORD) must be set");
        }
        return User.builder()
                .username(username)
                .password("{noop}" + password)
                .roles("ADMIN")
                .build();
    }
}
