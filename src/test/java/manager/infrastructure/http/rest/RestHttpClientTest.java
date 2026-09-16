package manager.infrastructure.http.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import io.micrometer.core.instrument.Timer;

class RestHttpClientTest {

    @Test
    void get_unreachableHost_recordsErrorTimer() {
        SimpleMeterRegistry registry = new SimpleMeterRegistry();
        RestHttpClient client = new RestHttpClient(registry);

        assertThatThrownBy(() -> client.get("http://127.0.0.1:1/"))
                .isInstanceOf(RuntimeException.class);

        Timer timer = registry.find("http.client.requests")
                .tag("client", "rest")
                .tag("outcome", "error")
                .timer();
        assertThat(timer).isNotNull();
        assertThat(timer.count()).isEqualTo(1);
    }
}
