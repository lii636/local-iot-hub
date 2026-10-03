package manager.infrastructure.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.SecurityContextHolderFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    UserDetailsService userDetailsService(
            PasswordEncoder passwordEncoder,
            @Value("${app.admin.username}") String username,
            @Value("${app.admin.password}") String password) {
        if (username == null || username.isBlank()) {
            throw new IllegalStateException("app.admin.username (ADMIN_USERNAME) must be set");
        }
        if (password == null || password.isBlank()) {
            throw new IllegalStateException("app.admin.password (ADMIN_PASSWORD) must be set");
        }
        return new InMemoryUserDetailsManager(
                User.builder()
                        .username(username)
                        .password(passwordEncoder.encode(password))
                        .roles("ADMIN")
                        .build());
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, JsonSecurityHandlers securityHandlers)
            throws Exception {
        http.csrf(csrf -> csrf.disable())
                .sessionManagement(
                        session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(
                        auth ->
                                auth.requestMatchers("/actuator/**")
                                        .permitAll()
                                        .requestMatchers(
                                                "/v3/api-docs/**",
                                                "/swagger-ui/**",
                                                "/swagger-ui.html")
                                        .permitAll()
                                        .requestMatchers("/home/**")
                                        .permitAll()
                                        .requestMatchers(HttpMethod.GET, "/gateways/**")
                                        .permitAll()
                                        .requestMatchers(
                                                HttpMethod.POST, "/gateways/*/devices/lights/**")
                                        .permitAll()
                                        .requestMatchers(HttpMethod.POST, "/state/refresh")
                                        .permitAll()
                                        .requestMatchers(HttpMethod.POST, "/gateways", "/gateways/**")
                                        .authenticated()
                                        .requestMatchers(HttpMethod.PUT, "/gateways/**")
                                        .authenticated()
                                        .requestMatchers(HttpMethod.PATCH, "/gateways/**")
                                        .authenticated()
                                        .requestMatchers(HttpMethod.DELETE, "/gateways/**")
                                        .authenticated()
                                        .anyRequest()
                                        .permitAll())
                .httpBasic(Customizer.withDefaults())
                .exceptionHandling(
                        exceptions ->
                                exceptions
                                        .authenticationEntryPoint(securityHandlers)
                                        .accessDeniedHandler(securityHandlers))
                .addFilterAfter(new UserMdcFilter(), SecurityContextHolderFilter.class);
        return http.build();
    }
}
