package manager.infrastructure.http.rest;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import manager.control.model.response.CommandResponse;
import manager.infrastructure.http.HttpExecutor;

@Component
public class RestHttpClient implements HttpExecutor{

    @Override
    public CommandResponse get(String url) {
        ResponseEntity<String> response = 
        RestClient.create()
        .get()
        .uri(url)
        .retrieve()
        .toEntity(String.class);
        System.out.println(url);
        return new CommandResponse(response.getStatusCode().value(), response.getBody());
    }
    
}
