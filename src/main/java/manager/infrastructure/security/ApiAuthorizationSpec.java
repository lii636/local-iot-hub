package manager.infrastructure.security;

import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.stereotype.Component;

@Component
public class ApiAuthorizationSpec
        implements Customizer<
                AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry> {

    @Override
    public void customize(
            AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry
                    auth) {
        auth.requestMatchers("/actuator/**")
                .permitAll()
                .requestMatchers("/home/**")
                .permitAll()
                .requestMatchers(HttpMethod.GET, "/gateways/**")
                .permitAll()
                .requestMatchers(HttpMethod.GET, "/inventory")
                .permitAll()
                .requestMatchers(HttpMethod.POST, "/gateways/*/devices/lights/**")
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
                .permitAll();
    }
}
