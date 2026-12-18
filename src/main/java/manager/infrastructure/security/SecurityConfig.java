package manager.infrastructure.security;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.SecurityContextHolderFilter;

import manager.exception.shared.SecurityAuthHandlers;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    FilterRegistrationBean<UserMdcFilter> userMdcFilterRegistration(UserMdcFilter userMdcFilter) {
        FilterRegistrationBean<UserMdcFilter> registration =
                new FilterRegistrationBean<>(userMdcFilter);
        registration.setEnabled(false);
        return registration;
    }

    /**
     * Path policy comes from {@link ApiAuthorizationSpec}, applied automatically as a
     * top-level {@code Customizer} bean by Spring Security's {@code HttpSecurity} factory.
     */
    @Bean
    SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            SecurityAuthHandlers securityHandlers,
            UserMdcFilter userMdcFilter)
            throws Exception {
        http.csrf(csrf -> csrf.disable())
                .sessionManagement(
                        session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .httpBasic(basic -> basic.authenticationEntryPoint(securityHandlers))
                .exceptionHandling(
                        exceptions ->
                                exceptions
                                        .authenticationEntryPoint(securityHandlers)
                                        .accessDeniedHandler(securityHandlers))
                .addFilterAfter(userMdcFilter, SecurityContextHolderFilter.class);
        return http.build();
    }
}
