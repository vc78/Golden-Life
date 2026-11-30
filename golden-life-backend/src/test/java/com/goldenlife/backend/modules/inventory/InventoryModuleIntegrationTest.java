package com.goldenlife.backend.modules.inventory;

import com.goldenlife.backend.modules.inventory.dto.request.CreateWarehouseRequest;
import com.goldenlife.backend.modules.inventory.enums.WarehouseType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import tools.jackson.databind.ObjectMapper;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class InventoryModuleIntegrationTest {

    @Autowired
    private WebApplicationContext context;
    @Autowired
    private ObjectMapper objectMapper;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();
    }

    @Test
    @DisplayName("Unauthenticated access to inventory endpoints is rejected and CUSTOMER cannot mutate warehouses")
    void inventoryAuthorizationChecks() throws Exception {
        mockMvc.perform(get("/api/v1/inventory/warehouses"))
                .andExpect(status().isUnauthorized());

        CreateWarehouseRequest req = new CreateWarehouseRequest(
                "WH-IT-01", "Integration Test Warehouse", WarehouseType.CENTRAL, null,
                null, null, null, "Plot 1", null, "Hyderabad", null, "Telangana", "India", "500001"
        );

        mockMvc.perform(post("/api/v1/inventory/warehouses")
                        .with(user("customer@example.com").roles("CUSTOMER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isForbidden());
    }
}
