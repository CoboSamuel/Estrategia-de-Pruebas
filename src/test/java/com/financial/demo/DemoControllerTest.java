package com.financial.demo;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.financial.transaction.TransactionRepository;

@SpringBootTest
@AutoConfigureMockMvc
class DemoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TransactionRepository transactionRepository;

    @BeforeEach
    void cleanDatabase() {
        transactionRepository.deleteAll();
    }

    @Test
    void calcular_comision_desde_el_panel() throws Exception {
        mockMvc.perform(post("/api/demo/commission")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":1000.00}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.amount").value(1000.0))
                .andExpect(jsonPath("$.commission").value(10.0))
                .andExpect(jsonPath("$.tier").value("FIRST"));
    }

    @Test
    void rechazar_monto_invalido_desde_el_panel() throws Exception {
        mockMvc.perform(post("/api/demo/commission")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":-1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    void registrar_y_consultar_transaccion_desde_el_panel() throws Exception {
        mockMvc.perform(post("/api/demo/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "reference": "TX-DEMO-1",
                                  "amount": 25.00,
                                  "transactionDate": "2026-12-07T10:00:00",
                                  "status": "COMPLETED"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.reference").value("TX-DEMO-1"));

        mockMvc.perform(get("/api/demo/transactions")
                        .param("from", "2026-12-07T10:00:00")
                        .param("to", "2026-12-07T10:00:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].reference").value("TX-DEMO-1"))
                .andExpect(jsonPath("$[0].amount").value(25.0));
    }

    @Test
    void simular_pago_aprobado_y_rechazado() throws Exception {
        mockMvc.perform(post("/api/demo/payment")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "transactionId": "TX-APPROVED-DEMO",
                                  "amount": 100.00,
                                  "currency": "USD",
                                  "outcome": "APPROVED"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.simulated").value(true))
                .andExpect(jsonPath("$.status").value("APPROVED"));

        mockMvc.perform(post("/api/demo/payment")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "transactionId": "TX-DECLINED-DEMO",
                                  "amount": 100.00,
                                  "currency": "USD",
                                  "outcome": "DECLINED"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.simulated").value(true))
                .andExpect(jsonPath("$.status").value("DECLINED"));
    }

    @Test
    void ejecutar_smoke_checks_del_panel() throws Exception {
        mockMvc.perform(post("/api/demo/smoke"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.passed").value(true))
                .andExpect(jsonPath("$.checks.length()").value(6))
                .andExpect(jsonPath("$.checks[0].passed").value(true))
                .andExpect(jsonPath("$.checks[5].passed").value(true));
    }
}
