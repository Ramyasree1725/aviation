package com.aeromaintain;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AeroMaintainIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    private String login(String email) throws Exception {
        String body = "{\"email\":\"" + email + "\",\"password\":\"Aero@1234\"}";
        MvcResult res = mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isOk())
            .andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString()).get("data").get("accessToken").asText();
    }

    @Test
    void verifiesSeededCountsRbacOrgIsolationAndBusinessRules() throws Exception {
        String adminToken = login("superadmin@aeromaintain.demo");
        String techToken = login("technician@aeromaintain.demo");
        String invToken = login("inventory@aeromaintain.demo");

        // 1. Verify seeded counts via dashboard
        MvcResult dash = mockMvc.perform(get("/api/v1/reports/dashboard").header("Authorization", "Bearer " + adminToken))
            .andExpect(status().isOk()).andReturn();
        JsonNode kpis = objectMapper.readTree(dash.getResponse().getContentAsString()).get("data").get("kpis");
        assertThat(kpis.get("totalAircraft").asInt()).isEqualTo(20);
        assertThat(kpis.get("activeTechnicians").asInt()).isEqualTo(30);
        assertThat(kpis.get("expiredQualifications").asInt()).isGreaterThanOrEqualTo(3);

        // 2. RBAC & Organization isolation
        mockMvc.perform(get("/api/v1/users").header("Authorization", "Bearer " + techToken))
            .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/audit-logs").header("Authorization", "Bearer " + techToken))
            .andExpect(status().isForbidden());

        // Org-1 manager cannot access or mutate Org-2 aircraft directly via WO creation
        String mgrToken = login("manager@aeromaintain.demo");
        String crossOrgWo = "{\"aircraftId\":15,\"category\":\"Check\",\"priority\":\"MEDIUM\",\"plannedStartDate\":\"2026-12-12\",\"plannedCompletionDate\":\"2026-12-14\",\"description\":\"Cross org check\"}";
        mockMvc.perform(post("/api/v1/work-orders").header("Authorization", "Bearer " + mgrToken)
                .contentType(MediaType.APPLICATION_JSON).content(crossOrgWo))
            .andExpect(status().isForbidden());

        // 3. Duplicate aircraft registration blocked with 409 Conflict
        String dupAircraft = "{\"registrationNumber\":\"VT-SKY-001\",\"organizationId\":1,\"modelId\":1,\"serialNumber\":\"MSN-DUP-999\",\"operatorName\":\"SkyLine\",\"manufacturingDate\":\"2020-01-01\",\"registrationDate\":\"2020-02-01\"}";
        mockMvc.perform(post("/api/v1/aircraft").header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON).content(dupAircraft))
            .andExpect(status().isConflict());

        // 4. Negative spare parts inventory blocked with 400 Bad Request
        String negInv = "{\"sparePartId\":1,\"organizationId\":1,\"movementType\":\"ISSUE\",\"quantityDelta\":-99999,\"notes\":\"Exceeds stock\"}";
        mockMvc.perform(post("/api/v1/inventory/adjust").header("Authorization", "Bearer " + invToken)
                .contentType(MediaType.APPLICATION_JSON).content(negInv))
            .andExpect(status().isBadRequest());

        // 5. Closed work order cannot be modified (409 Conflict)
        mockMvc.perform(patch("/api/v1/work-orders/1/status?status=IN_PROGRESS").header("Authorization", "Bearer " + adminToken))
            .andExpect(status().isConflict());
    }
}
