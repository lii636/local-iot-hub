package manager.support;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;

import org.springframework.test.web.servlet.request.RequestPostProcessor;

public final class SecurityTestSupport {

    public static final String ADMIN_USERNAME = "admin";
    public static final String ADMIN_PASSWORD = "test-admin-password";

    private SecurityTestSupport() {
    }

    public static RequestPostProcessor adminBasic() {
        return httpBasic(ADMIN_USERNAME, ADMIN_PASSWORD);
    }

    public static RequestPostProcessor badBasic() {
        return httpBasic(ADMIN_USERNAME, "wrong-password");
    }
}
