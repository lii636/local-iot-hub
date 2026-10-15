package manager.infrastructure.http.rest;

import java.net.URI;
import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import lombok.extern.slf4j.Slf4j;
import manager.infrastructure.http.HttpExecutor;
import manager.infrastructure.http.HttpResponse;

@Slf4j
@Component
public class RestHttpClient implements HttpExecutor {

    private final MeterRegistry meterRegistry;
    private final RestClient restClient;

    public RestHttpClient(
            MeterRegistry meterRegistry,
            @Value("${app.http.connect-timeout:5s}") Duration connectTimeout,
            @Value("${app.http.read-timeout:10s}") Duration readTimeout) {
        this.meterRegistry = meterRegistry;
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(connectTimeout);
        requestFactory.setReadTimeout(readTimeout);
        this.restClient = RestClient.builder().requestFactory(requestFactory).build();
    }

    @SuppressWarnings("null")
    @Override
    public HttpResponse get(String url) {
        Timer.Sample sample = Timer.start(meterRegistry);
        String outcome = "success";
        String host = safeHost(url);
        try {
            log.debug("Outbound GET host={}", host);
            ResponseEntity<String> response = restClient.get()
                    .uri(url)
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, (request, res) -> { })
                    .toEntity(String.class);
            log.debug("Outbound GET host={} status={}", host, response.getStatusCode().value());
            return new HttpResponse(response.getStatusCode().value(), response.getBody());
        } catch (RuntimeException e) {
            outcome = "error";
            log.warn("Outbound GET failed host={}", host, e);
            throw e;
        } finally {
            sample.stop(Timer.builder("http.client.requests")
                    .description("Outbound HTTP requests")
                    .tag("client", "rest")
                    .tag("outcome", outcome)
                    .register(meterRegistry));
        }
    }

    private static String safeHost(String url) {
        try {
            String host = URI.create(url).getHost();
            return host != null ? host : "unknown";
        } catch (IllegalArgumentException e) {
            return "unknown";
        }
    }
}
