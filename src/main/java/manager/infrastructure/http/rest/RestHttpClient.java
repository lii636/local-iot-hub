package manager.infrastructure.http.rest;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import manager.control.model.response.CommandResponse;
import manager.infrastructure.http.HttpExecutor;

@Component
public class RestHttpClient implements HttpExecutor {

    private final MeterRegistry meterRegistry;
    private final RestClient restClient;

    public RestHttpClient(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
        this.restClient = RestClient.create();
    }

    @Override
    public CommandResponse get(String url) {
        Timer.Sample sample = Timer.start(meterRegistry);
        String outcome = "success";
        try {
            ResponseEntity<String> response = restClient.get()
                    .uri(url)
                    .retrieve()
                    .toEntity(String.class);
            return new CommandResponse(response.getStatusCode().value(), response.getBody());
        } catch (RuntimeException e) {
            outcome = "error";
            throw e;
        } finally {
            sample.stop(Timer.builder("http.client.requests")
                    .description("Outbound HTTP calls to gateways")
                    .tag("client", "rest")
                    .tag("outcome", outcome)
                    .register(meterRegistry));
        }
    }
}
