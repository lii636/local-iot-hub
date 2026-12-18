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
    void get_2xx_returnsResponse() {
        server.enqueue(new MockResponse().setResponseCode(200).setBody("OFF;ON"));

        RestHttpClient client = new RestHttpClient(Duration.ofSeconds(2), Duration.ofSeconds(2));

        HttpResponse response = client.get(server.url("/ok").toString());

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.body()).isEqualTo("OFF;ON");
    }

    @Test
    void get_4xx_returnsHttpResponseWithStatus() {
        server.enqueue(new MockResponse().setResponseCode(404).setBody("denied"));

        RestHttpClient client = new RestHttpClient(Duration.ofSeconds(2), Duration.ofSeconds(2));

        HttpResponse response = client.get(server.url("/fail").toString());

        assertThat(response.statusCode()).isEqualTo(404);
        assertThat(response.body()).isEqualTo("denied");
    }

    @Test
    void get_unreachableHost_throws() {
        RestHttpClient client = new RestHttpClient(Duration.ofMillis(200), Duration.ofMillis(200));

        assertThatThrownBy(() -> client.get("http://127.0.0.1:1/"))
                .isInstanceOf(RuntimeException.class);
    }

    @Test
    void get_readTimeout_throws() {
        server.enqueue(new MockResponse()
                .setResponseCode(200)
                .setBody("slow")
                .setBodyDelay(2, TimeUnit.SECONDS));

        RestHttpClient client = new RestHttpClient(Duration.ofMillis(200), Duration.ofMillis(200));

        assertThatThrownBy(() -> client.get(server.url("/slow").toString()))
                .isInstanceOf(RuntimeException.class);
    }
}
