package com.habib.sessionservice;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.habib.sessionservice.entities.Session;
import com.habib.sessionservice.entities.SessionMode;
import com.habib.sessionservice.models.Child;
import com.habib.sessionservice.repositories.SessionEventRepository;
import com.habib.sessionservice.repositories.SessionRepository;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.AdditionalAnswers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

@SpringBootTest
@AutoConfigureMockMvc
class SessionServiceApplicationTests {

    private static final String SESSION = """
            {"childId": 1, "therapistCode": "TH-01", "mode": "SUPERVISED"}
            """;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CircuitBreakerRegistry circuitBreakers;

    @MockitoBean
    private SessionRepository sessionRepository;

    @MockitoBean
    private SessionEventRepository eventRepository;

    @MockitoBean
    private RestTemplate restTemplate;

    @BeforeEach
    void saveAnswersWithTheSameSession() {
        given(sessionRepository.save(any())).will(AdditionalAnswers.returnsFirstArg());
        circuitBreakers.circuitBreaker("childService").reset();
    }

    @Test
    void startSessionAnswers201() throws Exception {
        childServiceKnowsTheChild();

        postJson("/sessions", SESSION)
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.startedAt").isNotEmpty())
                .andExpect(jsonPath("$.endedAt").isEmpty());
    }

    @Test
    void startSessionWithoutTherapistAnswers400() throws Exception {
        postJson("/sessions", SESSION.replace("\"TH-01\"", "null"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void startSessionForUnknownChildAnswers422AndIsNoFailure() throws Exception {
        childServiceAnswers(HttpClientErrorException.create(HttpStatus.NOT_FOUND, "Not Found", null, null, null));

        postJson("/sessions", SESSION)
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.message").value("Child 1 does not exist"));

        assertThat(circuitBreakers.circuitBreaker("childService").getMetrics().getNumberOfFailedCalls()).isZero();
    }

    @Test
    void startSessionAnswers503WhenChildServiceIsDown() throws Exception {
        childServiceAnswers(new ResourceAccessException("Connection refused"));

        postJson("/sessions", SESSION).andExpect(status().isServiceUnavailable());
    }

    @Test
    void readSessionAnswersWithoutChildWhenChildServiceIsDown() throws Exception {
        storedSession(halfAnHourAgo(), null);
        childServiceAnswers(new ResourceAccessException("Connection refused"));

        mockMvc.perform(get("/sessions/7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.session.id").value(7))
                .andExpect(jsonPath("$.child").isEmpty())
                .andExpect(jsonPath("$.message").value("Child data is not available now"));
    }

    @Test
    void endSessionCalculatesDurationAndLimit() throws Exception {
        storedSession(halfAnHourAgo(), null);

        mockMvc.perform(put("/sessions/7/end"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.durationMinutes").value(30))
                .andExpect(jsonPath("$.overLimit").value(true));
    }

    @Test
    void addEventToEndedSessionAnswers409() throws Exception {
        storedSession(halfAnHourAgo(), LocalDateTime.now());

        postJson("/sessions/7/events", """
                {"room": "LETTERS", "source": "CHILD", "type": "ANSWER", "correct": true, "responseMs": 1800}
                """)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Session 7 is already ended"));
    }

    @Test
    void recordsThatArriveLaterKeepTheirRealTime() throws Exception {
        childServiceKnowsTheChild();
        postJson("/sessions", """
                {"childId": 1, "mode": "AUTOPILOT", "startedAt": "2026-01-10T17:00:00"}
                """)
                .andExpect(jsonPath("$.startedAt").value("2026-01-10T17:00:00"));

        storedSession(LocalDateTime.of(2026, 1, 10, 17, 0), null);
        given(eventRepository.save(any())).will(AdditionalAnswers.returnsFirstArg());
        postJson("/sessions/7/events", """
                {"room": "EMOTIONS", "source": "CHILD", "type": "ROOM_ENTERED", "occurredAt": "2026-01-10T17:05:00"}
                """)
                .andExpect(jsonPath("$.occurredAt").value("2026-01-10T17:05:00"));

        mockMvc.perform(put("/sessions/7/end").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"endedAt\": \"2026-01-10T17:40:00\"}"))
                .andExpect(jsonPath("$.endedAt").value("2026-01-10T17:40:00"))
                .andExpect(jsonPath("$.durationMinutes").value(40));
    }

    private void childServiceKnowsTheChild() {
        given(restTemplate.getForObject(anyString(), eq(Child.class), any(Object.class)))
                .willReturn(new Child(1L, "HB-001", 2018, 8, "MALE", 2, "Palestinian"));
    }

    private void childServiceAnswers(RuntimeException error) {
        given(restTemplate.getForObject(anyString(), eq(Child.class), any(Object.class))).willThrow(error);
    }

    private void storedSession(LocalDateTime startedAt, LocalDateTime endedAt) {
        Session session = new Session(7L, 1L, "TH-01", SessionMode.SUPERVISED, startedAt, endedAt);
        given(sessionRepository.findById(7L)).willReturn(Optional.of(session));
    }

    private LocalDateTime halfAnHourAgo() {
        return LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS).minusMinutes(30);
    }

    private ResultActions postJson(String address, String body) throws Exception {
        return mockMvc.perform(post(address).contentType(MediaType.APPLICATION_JSON).content(body));
    }
}
