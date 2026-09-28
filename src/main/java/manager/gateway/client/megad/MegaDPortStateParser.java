package manager.gateway.client.megad;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import manager.gateway.client.model.PortDigitalState;
import manager.gateway.client.model.PortReading;
import manager.infrastructure.http.HttpResponse;

@Component
public class MegaDPortStateParser {

    /**
     * Interprets a MegaD status HTTP response end-to-end: rejects non-2xx and
     * missing/blank bodies, then parses port tokens from the body.
     */
    public List<PortReading> parse(HttpResponse response) {
        if (response == null) {
            throw new IllegalStateException("MegaD status response is missing");
        }
        int status = response.statusCode();
        if (status < 200 || status >= 300) {
            throw new IllegalStateException("MegaD status request failed with HTTP " + status);
        }
        String body = response.body();
        if (body == null || body.isBlank()) {
            throw new IllegalStateException("MegaD status response body is empty");
        }
        return parseBody(body);
    }

    private List<PortReading> parseBody(String body) {
        String[] tokens = body.trim().split(";", -1);
        List<PortReading> readings = new ArrayList<>();
        for (int port = 0; port < tokens.length; port++) {
            PortReading reading = parseToken(port, tokens[port].trim());
            if (reading != null) {
                readings.add(reading);
            }
        }
        return List.copyOf(readings);
    }

    private PortReading parseToken(int port, String token) {
        if (token.isEmpty()) {
            return null;
        }
        if ("ON".equalsIgnoreCase(token)) {
            return PortReading.digital(port, PortDigitalState.ON);
        }
        if ("OFF".equalsIgnoreCase(token)) {
            return PortReading.digital(port, PortDigitalState.OFF);
        }

        int slash = token.indexOf('/');
        if (slash > 0) {
            String head = token.substring(0, slash);
            if ("ON".equalsIgnoreCase(head) || "OFF".equalsIgnoreCase(head)) {
                return null;
            }
        }
        if (token.indexOf(':') >= 0) {
            return null;
        }

        try {
            int level = Integer.parseInt(token);
            if (level >= 0 && level <= 255) {
                return PortReading.level(port, level);
            }
        } catch (NumberFormatException ignored) {
            return null;
        }
        return null;
    }
}
