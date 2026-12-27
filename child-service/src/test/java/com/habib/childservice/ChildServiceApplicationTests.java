package com.habib.childservice;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.habib.childservice.entities.Child;
import com.habib.childservice.repositories.ChildRepository;
import java.time.Year;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@SpringBootTest
@AutoConfigureMockMvc
class ChildServiceApplicationTests {

    private static final String CHILD = """
            {"code": "HB-001", "birthYear": 2018, "gender": "MALE", "supportLevel": 2, "dialect": "Palestinian"}
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ChildRepository childRepository;

    @Test
    void createChildAnswers201WithLocationAndAge() throws Exception {
        given(childRepository.save(any())).willAnswer(call -> {
            Child child = call.getArgument(0);
            child.setId(1L);
            return child;
        });

        postChild(CHILD)
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/children/1"))
                .andExpect(jsonPath("$.code").value("HB-001"))
                .andExpect(jsonPath("$.age").value(Year.now().getValue() - 2018));
    }

    @Test
    void createChildWithUsedCodeAnswers409() throws Exception {
        given(childRepository.existsByCode("HB-001")).willReturn(true);

        postChild(CHILD)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Code HB-001 is already used"));
    }

    @Test
    void createChildWithInvalidFieldsAnswers400() throws Exception {
        String nameAndWrongLevel = CHILD.replace("HB-001", "Sami").replace(": 2,", ": 5,");

        postChild(nameAndWrongLevel)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("code must look like HB-001, supportLevel must be less than or equal to 3"));
    }

    @Test
    void readUnknownChildAnswers404() throws Exception {
        given(childRepository.findById(99L)).willReturn(Optional.empty());

        mockMvc.perform(get("/children/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Child 99 was not found"));
    }

    private ResultActions postChild(String body) throws Exception {
        return mockMvc.perform(post("/children").contentType(MediaType.APPLICATION_JSON).content(body));
    }
}
