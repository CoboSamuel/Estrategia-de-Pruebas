package com.financial.payment;

import java.util.Objects;

import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

public final class HttpPaymentClient implements PaymentClient {

    private final RestClient restClient;

    public HttpPaymentClient(String baseUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(Objects.requireNonNull(baseUrl, "baseUrl no puede ser null"))
                .build();
    }

    @Override
    public PaymentAuthorizationResponse authorize(PaymentAuthorizationRequest request) {
        Objects.requireNonNull(request, "request no puede ser null");

        try {
            PaymentAuthorizationResponse response = restClient.post()
                    .uri("/payments/authorize")
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .body(PaymentAuthorizationResponse.class);

            if (response == null) {
                throw new PaymentProviderException("El proveedor devolvió una respuesta vacía", -1);
            }
            return response;
        } catch (PaymentProviderException exception) {
            throw exception;
        } catch (RestClientResponseException exception) {
            throw new PaymentProviderException(
                    "El proveedor devolvió HTTP " + exception.getStatusCode().value(),
                    exception.getStatusCode().value(),
                    exception);
        } catch (RestClientException exception) {
            throw new PaymentProviderException(
                    "No se pudo interpretar la respuesta del proveedor",
                    -1,
                    exception);
        }
    }
}
