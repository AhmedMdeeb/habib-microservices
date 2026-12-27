package com.habib.configserver;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class ConfigServerApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void sessionServiceGetsItsOwnAndTheSharedSettings() throws Exception {
        mockMvc.perform(get("/session-service/default"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.propertySources[0].source['habib.session.max-minutes']").value(25))
                .andExpect(jsonPath("$.propertySources[1].source['eureka.client.service-url.defaultZone']").exists());
    }
}
