package manager.infrastructure.http.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.time.Duration;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import manager.infrastructure.http.HttpResponse;

import io.micrometer.core.instrument.Timer;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;

@Tag("unit")
class RestHttpClientUnitTest {

    private MockWebServer server;

    @BeforeEach
    void setUp() throws IOException {
        server = new MockWebServer();
        server.start();
    }

    @AfterEach
    void tearDown() throws IOException {
        server.shutdown();
    }

    @Test
    void get_2xx_returnsResponseAndRecordsSuccessTimer() {
        server.enqueue(new MockResponse().setResponseCode(200).setBody("OFF;ON"));

        SimpleMeterRegistry registry = new SimpleMeterRegistry();
        RestHttpClient client = new RestHttpClient(registry, Duration.ofSeconds(2), Duration.ofSeconds(2));

        HttpResponse response = client.get(server.url("/ok").toString());

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.body()).isEqualTo("OFF;ON");
        Timer timer = registry.find("http.client.requests")
                .tag("client", "rest")
                .tag("outcome", "success")
                .timer();
        assertThat(timer).isNotNull();
        assertThat(timer.count()).isEqualTo(1);
    }

    @Test
    void get_4xx_returnsHttpResponseWithStatus() {
        server.enqueue(new MockResponse().setResponseCode(404).setBody("denied"));

        SimpleMeterRegistry registry = new SimpleMeterRegistry();
        RestHttpClient client = new RestHttpClient(registry, Duration.ofSeconds(2), Duration.ofSeconds(2));

        HttpResponse response = client.get(server.url("/fail").toString());

        assertThat(response.statusCode()).isEqualTo(404);
        assertThat(response.body()).isEqualTo("denied");
        Timer timer = registry.find("http.client.requests")
                .tag("client", "rest")
                .tag("outcome", "success")
                .timer();
        assertThat(timer).isNotNull();
        assertThat(timer.count()).isEqualTo(1);
    }

    @Test
    void get_unreachableHost_recordsErrorTimer() {
        SimpleMeterRegistry registry = new SimpleMeterRegistry();
        RestHttpClient client = new RestHttpClient(registry, Duration.ofMillis(200), Duration.ofMillis(200));

        assertThatThrownBy(() -> client.get("http://127.0.0.1:1/"))
                .isInstanceOf(RuntimeException.class);

        Timer timer = registry.find("http.client.requests")
                .tag("client", "rest")
                .tag("outcome", "error")
                .timer();
        assertThat(timer).isNotNull();
        assertThat(timer.count()).isEqualTo(1);
    }

    @Test
    void get_readTimeout_recordsErrorTimer() {
        server.enqueue(new MockResponse()
                .setResponseCode(200)
                .setBody("slow")
                .setBodyDelay(2, TimeUnit.SECONDS));

        SimpleMeterRegistry registry = new SimpleMeterRegistry();
        RestHttpClient client = new RestHttpClient(registry, Duration.ofMillis(200), Duration.ofMillis(200));

        assertThatThrownBy(() -> client.get(server.url("/slow").toString()))
                .isInstanceOf(RuntimeException.class);

        Timer timer = registry.find("http.client.requests")
                .tag("client", "rest")
                .tag("outcome", "error")
                .timer();
        assertThat(timer).isNotNull();
        assertThat(timer.count()).isEqualTo(1);
    }
}
