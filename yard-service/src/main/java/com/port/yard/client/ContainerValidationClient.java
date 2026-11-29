
package com.port.yard.client;

import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Component
public class ContainerValidationClient {

    private final RestClient restClient;

    public ContainerValidationClient(RestClient.Builder builder) {
        this.restClient = builder.build();
    }

    public boolean containerExists(Long containerId) {

        try {
            ServletRequestAttributes attributes =
                    (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();

            String authToken = null;

            if (attributes != null) {
                authToken = attributes.getRequest()
                        .getHeader(HttpHeaders.AUTHORIZATION);
            }

            final String token = authToken;

            restClient.get()
                    .uri("http://CONTAINER-SERVICE/containers/{id}", containerId)
                    .headers(headers -> {
                        if (token != null && !token.isBlank()) {
                            headers.set(HttpHeaders.AUTHORIZATION, token);
                        }
                    })
                    .retrieve()
                    .toBodilessEntity();

            return true;

        } catch (HttpClientErrorException.NotFound ex) {
            return false;
        }
    }
}
