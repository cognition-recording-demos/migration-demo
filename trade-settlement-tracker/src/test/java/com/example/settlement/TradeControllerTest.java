package com.example.settlement;

import com.example.settlement.dto.TradeRequest;
import com.example.settlement.entity.Direction;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Calendar;
import java.util.Date;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class TradeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getTrades_isPublic() throws Exception {
        mockMvc.perform(get("/api/trades"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    void bookTrade_returnsCreatedTrade() throws Exception {
        TradeRequest request = sampleRequest();

        mockMvc.perform(post("/api/trades")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.tradeReference").exists())
                .andExpect(jsonPath("$.counterparty").value("ACME Securities"))
                .andExpect(jsonPath("$.currency").value("USD"))
                .andExpect(jsonPath("$.direction").value("BUY"));
    }

    @Test
    @WithMockUser
    void bookTrade_withMissingFields_returnsBadRequest() throws Exception {
        // counterparty and instrument deliberately omitted
        String invalidJson = "{\"direction\":\"BUY\",\"currency\":\"US\"}";

        mockMvc.perform(post("/api/trades")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.counterparty").exists());
    }

    private static TradeRequest sampleRequest() {
        Date today = new Date();
        Calendar cal = Calendar.getInstance();
        cal.setTime(today);
        cal.add(Calendar.DAY_OF_MONTH, 2);

        TradeRequest request = new TradeRequest();
        request.setCounterparty("ACME Securities");
        request.setInstrument("AAPL");
        request.setDirection(Direction.BUY);
        request.setQuantity(new BigDecimal("1000"));
        request.setPrice(new BigDecimal("187.45"));
        request.setCurrency("USD");
        request.setTradeDate(today);
        request.setSettlementDate(cal.getTime());
        return request;
    }
}
