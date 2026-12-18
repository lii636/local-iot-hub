package manager.infrastructure.http.rest;

import java.net.URI;
import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import lombok.extern.slf4j.Slf4j;
import manager.infrastructure.http.HttpExecutor;
import manager.infrastructure.http.HttpResponse;

@Slf4j
@Component
public class RestHttpClient implements HttpExecutor {

    private final RestClient restClient;

    public RestHttpClient(
            @Value("${app.http.connect-timeout:5s}") Duration connectTimeout,
            @Value("${app.http.read-timeout:10s}") Duration readTimeout) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(connectTimeout);
        requestFactory.setReadTimeout(readTimeout);
        this.restClient = RestClient.builder().requestFactory(requestFactory).build();
    }

    @SuppressWarnings("null")
    @Override
    public HttpResponse get(String url) {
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
            log.warn("Outbound GET failed host={}", host, e);
            throw e;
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
