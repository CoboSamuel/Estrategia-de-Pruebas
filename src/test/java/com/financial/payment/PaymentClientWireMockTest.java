package com.financial.payment;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.containing;
import static com.github.tomakehurst.wiremock.client.WireMock.equalToJson;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import com.github.tomakehurst.wiremock.junit5.WireMockExtension;

import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;

class PaymentClientWireMockTest {

    @RegisterExtension
    static WireMockExtension wireMock = WireMockExtension.newInstance()
            .options(wireMockConfig().dynamicPort())
            .build();

    @Test
    void autorizar_pago_aprobado_con_wiremock() {
        // Arrange
        PaymentAuthorizationRequest request = request("TX-APPROVED", "100.00");
        wireMock.stubFor(post(urlEqualTo("/payments/authorize"))
                .withHeader("Content-Type", containing("application/json"))
                .withRequestBody(equalToJson(requestJson("TX-APPROVED", "100.00")))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody(responseJson("AUTH-APPROVED", "APPROVED"))));
        PaymentClient client = client();

        // Act
        PaymentAuthorizationResponse response = client.authorize(request);

        // Assert
        assertThat(response.authorizationId()).isEqualTo("AUTH-APPROVED");
        assertThat(response.status()).isEqualTo("APPROVED");
        wireMock.verify(1, postRequestedFor(urlEqualTo("/payments/authorize")));
    }

    @Test
    void autorizar_pago_rechazado_con_wiremock() {
        // Arrange
        PaymentAuthorizationRequest request = request("TX-DECLINED", "100.00");
        wireMock.stubFor(post(urlEqualTo("/payments/authorize"))
                .withRequestBody(equalToJson(requestJson("TX-DECLINED", "100.00")))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody(responseJson("AUTH-DECLINED", "DECLINED"))));

        // Act
        PaymentAuthorizationResponse response = client().authorize(request);

        // Assert
        assertThat(response.authorizationId()).isEqualTo("AUTH-DECLINED");
        assertThat(response.status()).isEqualTo("DECLINED");
    }

    @Test
    void error_503_del_proveedor_se_convierte_en_excepcion_de_dominio() {
        // Arrange
        wireMock.stubFor(post(urlEqualTo("/payments/authorize"))
                .willReturn(aResponse().withStatus(503).withBody("provider unavailable")));

        // Act
        PaymentProviderException exception = catchThrowableOfType(
                () -> client().authorize(request("TX-ERROR", "25.00")),
                PaymentProviderException.class);

        // Assert
        assertThat(exception).isNotNull();
        assertThat(exception.getStatusCode()).isEqualTo(503);
    }

    @Test
    void estado_http_404_inesperado_se_convierte_en_excepcion_de_dominio() {
        // Arrange
        wireMock.stubFor(post(urlEqualTo("/payments/authorize"))
                .willReturn(aResponse().withStatus(404).withBody("not found")));

        // Act
        PaymentProviderException exception = catchThrowableOfType(
                () -> client().authorize(request("TX-NOT-FOUND", "25.00")),
                PaymentProviderException.class);

        // Assert
        assertThat(exception).isNotNull();
        assertThat(exception.getStatusCode()).isEqualTo(404);
    }

    private PaymentClient client() {
        return new HttpPaymentClient("http://localhost:" + wireMock.getRuntimeInfo().getHttpPort());
    }

    private PaymentAuthorizationRequest request(String transactionId, String amount) {
        return new PaymentAuthorizationRequest(transactionId, new BigDecimal(amount), "USD");
    }

    private String requestJson(String transactionId, String amount) {
        return """
                {
                  "transactionId": "%s",
                  "amount": %s,
                  "currency": "USD"
                }
                """.formatted(transactionId, amount);
    }

    private String responseJson(String authorizationId, String status) {
        return """
                {
                  "authorizationId": "%s",
                  "status": "%s"
                }
                """.formatted(authorizationId, status);
    }
}
