package com.example.payment.controller;

import com.example.payment.dto.PaymentRequest;
import com.example.payment.dto.PaymentResponse;
import com.example.payment.dto.PaymentUpdateRequest;
import com.example.payment.entity.PaymentStatus;
import com.example.payment.exception.InvalidPaymentException;
import com.example.payment.exception.InvalidPaymentStateException;
import com.example.payment.exception.PaymentNotFoundException;
import com.example.payment.service.PaymentCreationResult;
import com.example.payment.service.PaymentService;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PaymentController.class)
class PaymentControllerTest {

    private static final String BASE_URL = "/api/v1/payments";
    private static final String KEY_HEADER = "Idempotency-Key";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper objectMapper;

    @MockitoBean
    private PaymentService paymentService;

    private final UUID id = UUID.fromString("11111111-1111-1111-1111-111111111111");

    private final PaymentRequest validRequest = new PaymentRequest(
            "1234567890", "0987654321", new BigDecimal("2500.50"), "INR", "Rent");

    private final PaymentResponse response = new PaymentResponse(
            id, "******7890", "******4321", new BigDecimal("2500.50"), "INR", "Rent",
            PaymentStatus.PENDING, Instant.parse("2026-11-14T10:00:00Z"), Instant.parse("2026-11-14T10:00:00Z"));

    // ---------- POST ----------

    @Test
    void create_returns201WithLocationHeader() throws Exception {
        when(paymentService.create(eq("key-1"), any(PaymentRequest.class)))
                .thenReturn(new PaymentCreationResult(response, true));

        mockMvc.perform(post(BASE_URL)
                        .header(KEY_HEADER, "key-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/v1/payments/" + id))
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.fromAccount").value("******7890"));
    }

    @Test
    void create_returns200WhenRequestIsReplayed() throws Exception {
        when(paymentService.create(eq("key-1"), any(PaymentRequest.class)))
                .thenReturn(new PaymentCreationResult(response, false));

        mockMvc.perform(post(BASE_URL)
                        .header(KEY_HEADER, "key-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()));
    }

    @Test
    void create_returns400WhenIdempotencyKeyHeaderIsMissing() throws Exception {
        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Missing required header: Idempotency-Key"));
    }

    @Test
    void create_returns400WhenBodyIsInvalid() throws Exception {
        PaymentRequest invalid = new PaymentRequest("123", "0987654321", new BigDecimal("0"), "usd", null);

        mockMvc.perform(post(BASE_URL)
                        .header(KEY_HEADER, "key-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.fieldErrors.fromAccount").exists())
                .andExpect(jsonPath("$.fieldErrors.amount").exists())
                .andExpect(jsonPath("$.fieldErrors.currency").exists());
    }

    @Test
    void create_returns400WhenJsonIsMalformed() throws Exception {
        mockMvc.perform(post(BASE_URL)
                        .header(KEY_HEADER, "key-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ not json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Malformed JSON request"));
    }

    @Test
    void create_returns422WhenBusinessRuleFails() throws Exception {
        when(paymentService.create(eq("key-1"), any(PaymentRequest.class)))
                .thenThrow(new InvalidPaymentException("Source and destination accounts must be different"));

        mockMvc.perform(post(BASE_URL)
                        .header(KEY_HEADER, "key-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.status").value(422));
    }

    // ---------- GET ----------

    @Test
    void getById_returns200() throws Exception {
        when(paymentService.getById(id)).thenReturn(response);

        mockMvc.perform(get(BASE_URL + "/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.currency").value("INR"));
    }

    @Test
    void getById_returns404WhenMissing() throws Exception {
        when(paymentService.getById(id)).thenThrow(new PaymentNotFoundException(id));

        mockMvc.perform(get(BASE_URL + "/" + id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Payment not found with id " + id));
    }

    @Test
    void getById_returns400WhenIdIsNotAUuid() throws Exception {
        mockMvc.perform(get(BASE_URL + "/abc"))
                .andExpect(status().isBadRequest());
    }

//    @Test
//    void getAll_returnsList() throws Exception {
//        when(paymentService.getAll(null)).thenReturn(List.of(response));
//
//        mockMvc.perform(get(BASE_URL))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$.length()").value(1));
//    }

//    @Test
//    void getAll_filtersByStatus() throws Exception {
//        when(paymentService.getAll(PaymentStatus.PENDING)).thenReturn(List.of(response));
//
//        mockMvc.perform(get(BASE_URL).param("status", "PENDING"))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$[0].status").value("PENDING"));
//    }

    @Test
    void getAll_returns400ForUnknownStatus() throws Exception {
        mockMvc.perform(get(BASE_URL).param("status", "UNKNOWN"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid value for parameter 'status'"));
    }

    // ---------- PUT ----------

    @Test
    void update_returns200() throws Exception {
        when(paymentService.update(eq(id), any(PaymentUpdateRequest.class))).thenReturn(response);

        mockMvc.perform(put(BASE_URL + "/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new PaymentUpdateRequest(new BigDecimal("2500.50"), "Rent"))))
                .andExpect(status().isOk());
    }

    @Test
    void update_returns409WhenPaymentIsNoLongerPending() throws Exception {
        when(paymentService.update(eq(id), any(PaymentUpdateRequest.class)))
                .thenThrow(new InvalidPaymentStateException("Payment cannot be updated because its status is COMPLETED"));

        mockMvc.perform(put(BASE_URL + "/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new PaymentUpdateRequest(new BigDecimal("10.00"), "x"))))
                .andExpect(status().isConflict());
    }

    // ---------- DELETE (cancel) ----------

    @Test
    void cancel_returns204() throws Exception {
        mockMvc.perform(delete(BASE_URL + "/" + id))
                .andExpect(status().isNoContent());
    }

    @Test
    void cancel_returns404WhenMissing() throws Exception {
        doThrow(new PaymentNotFoundException(id)).when(paymentService).cancel(id);

        mockMvc.perform(delete(BASE_URL + "/" + id))
                .andExpect(status().isNotFound());
    }
}
