package com.example.carins;

import com.example.carins.service.CarService;
import com.example.carins.web.dto.ClaimDto;
import com.example.carins.web.dto.InsurancePolicyDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class CarInsuranceIntegrationTests {

    @Autowired
    CarService service;

    @Test
    void insuranceValidityBasic() {
        assertTrue(service.isInsuranceValid(1L, LocalDate.parse("2024-06-01")));
        assertTrue(service.isInsuranceValid(1L, LocalDate.parse("2025-06-01")));
        assertFalse(service.isInsuranceValid(2L, LocalDate.parse("2025-02-01")));
    }

    @Autowired
    private MockMvc mockMvc;

    @Test
    void createPolicy_success() throws Exception {
        String json = """
                {
                    "carId": 1,
                    "provider": "Hellas",
                    "startDate": "2029-08-21",
                    "endDate": "2030-02-20"
                }
                """;

        mockMvc.perform(post("/api/create-policy")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.provider").value("Hellas"))
                .andExpect(jsonPath("$.carId").value(1));
    }

    @Test
    void createPolicy_carNotFound() throws Exception {
        String json = """
                {
                    "carId": 999,
                    "provider": "Hellas",
                    "startDate": "2025-08-21",
                    "endDate": "2026-02-20"
                }
                """;

        mockMvc.perform(post("/api/create-policy")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("Car not found")));
    }

    @Test
    void registerClaim_success() throws Exception {
        String json = """
                {
                    "claimDate": "2025-09-01",
                    "description": "Small scratch",
                    "amount": 500
                }
                """;

        mockMvc.perform(post("/api/cars/1/claims")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.description").value("Small scratch"))
                .andExpect(jsonPath("$.amount").value(500));
    }

    @Test
    void getCarHistory_success() throws Exception {
        String claimJson = """
            {
                "claimDate": "2025-09-01",
                "description": "Small scratch",
                "amount": 500
            }
            """;

        mockMvc.perform(post("/api/cars/1/claims")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(claimJson))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/cars/1/history"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].description").value("Small scratch"))
                .andExpect(jsonPath("$[0].amount").value(500));
    }


    @Test
    void getCarHistory_carNotFound() throws Exception {
        mockMvc.perform(get("/api/cars/999/history"))
                .andExpect(status().isNotFound())
                .andExpect(content().string(containsString("Car with ID 999 not found")));
    }

    @Test
    void insuranceValid_success() throws Exception {
        mockMvc.perform(get("/api/cars/1/insurance-valid")
                        .param("date", "2024-06-01"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valid").value(true));
    }

    @Test
    void insuranceValid_carNotFound() throws Exception {
        mockMvc.perform(get("/api/cars/999/insurance-valid")
                        .param("date", "2024-06-01"))
                .andExpect(status().isNotFound())
                .andExpect(content().string(containsString("Car with ID 999 not found")));
    }

    @Test
    void insuranceValid_invalidDateFormat() throws Exception {
        mockMvc.perform(get("/api/cars/1/insurance-valid")
                        .param("date", "2024/06/01"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("Invalid date format")));
    }

    @Test
    void insuranceValid_impossibleDate() throws Exception {
        mockMvc.perform(get("/api/cars/1/insurance-valid")
                        .param("date", "2024-02-30"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("Day out of range")));
    }
}
