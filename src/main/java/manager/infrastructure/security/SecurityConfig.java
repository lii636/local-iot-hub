package manager.infrastructure.security;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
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

    @Bean
    SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            ApiAuthorizationSpec authorizationSpec,
            SecurityAuthHandlers securityHandlers,
            UserMdcFilter userMdcFilter)
            throws Exception {
        http.csrf(csrf -> csrf.disable())
                .sessionManagement(
                        session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(authorizationSpec)
                .httpBasic(Customizer.withDefaults())
                .exceptionHandling(
                        exceptions ->
                                exceptions
                                        .authenticationEntryPoint(securityHandlers)
                                        .accessDeniedHandler(securityHandlers))
                .addFilterAfter(userMdcFilter, SecurityContextHolderFilter.class);
        return http.build();
    }
}
