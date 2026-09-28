package manager.infrastructure.http.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.time.Duration;
import java.util.concurrent.Executors;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import com.sun.net.httpserver.HttpServer;

import io.micrometer.core.instrument.Timer;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import manager.infrastructure.http.HttpResponse;

class RestHttpClientIntegrationTest {

    private HttpServer server;

    @AfterEach
    void tearDown() {
        if (server != null) {
            server.stop(0);
        }
    }

    @Test
    void get_2xx_returnsResponseAndRecordsSuccessTimer() throws Exception {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/ok", exchange -> {
            byte[] body = "OFF;ON".getBytes();
            exchange.sendResponseHeaders(200, body.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(body);
            }
        });
        server.start();

        SimpleMeterRegistry registry = new SimpleMeterRegistry();
        RestHttpClient client = new RestHttpClient(registry, Duration.ofSeconds(2), Duration.ofSeconds(2));

        HttpResponse response = client.get(baseUrl() + "/ok");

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
    void get_4xx_returnsHttpResponseWithStatus() throws Exception {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/fail", exchange -> {
            byte[] body = "denied".getBytes();
            exchange.sendResponseHeaders(404, body.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(body);
            }
        });
        server.start();

        SimpleMeterRegistry registry = new SimpleMeterRegistry();
        RestHttpClient client = new RestHttpClient(registry, Duration.ofSeconds(2), Duration.ofSeconds(2));

        HttpResponse response = client.get(baseUrl() + "/fail");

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
    void get_readTimeout_recordsErrorTimer() throws Exception {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.setExecutor(Executors.newSingleThreadExecutor());
        server.createContext("/slow", exchange -> {
            try {
                Thread.sleep(2_000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            exchange.sendResponseHeaders(200, 0);
            exchange.close();
        });
        server.start();

        SimpleMeterRegistry registry = new SimpleMeterRegistry();
        RestHttpClient client = new RestHttpClient(registry, Duration.ofMillis(200), Duration.ofMillis(200));

        assertThatThrownBy(() -> client.get(baseUrl() + "/slow"))
                .isInstanceOf(RuntimeException.class);

        Timer timer = registry.find("http.client.requests")
                .tag("client", "rest")
                .tag("outcome", "error")
                .timer();
        assertThat(timer).isNotNull();
        assertThat(timer.count()).isEqualTo(1);
    }

    private String baseUrl() {
        return "http://127.0.0.1:" + server.getAddress().getPort();
    }
}
