package com.habib.sessionservice.services;

import com.habib.sessionservice.config.SessionProperties;
import com.habib.sessionservice.entities.EventType;
import com.habib.sessionservice.entities.Session;
import com.habib.sessionservice.entities.SessionEvent;
import com.habib.sessionservice.entities.SessionMode;
import com.habib.sessionservice.models.ChildAnswer;
import com.habib.sessionservice.models.ChildAnswer.Status;
import com.habib.sessionservice.models.EventRequest;
import com.habib.sessionservice.models.EventResponse;
import com.habib.sessionservice.models.SessionDetails;
import com.habib.sessionservice.models.SessionRequest;
import com.habib.sessionservice.models.SessionResponse;
import com.habib.sessionservice.repositories.SessionEventRepository;
import com.habib.sessionservice.repositories.SessionRepository;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class SessionService {

    @Autowired
    private SessionRepository sessionRepository;

    @Autowired
    private SessionEventRepository eventRepository;

    @Autowired
    private ChildClient childClient;

    @Autowired
    private SessionProperties properties;

    public SessionResponse startSession(SessionRequest request) {
        checkTherapist(request);
        ChildAnswer answer = childClient.findChild(request.getChildId());
        if (answer.getStatus() == Status.NOT_FOUND) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY,
                    "Child " + request.getChildId() + " does not exist");
        }
        if (answer.getStatus() == Status.SERVICE_DOWN) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "The session was not started, because the child cannot be checked now");
        }
        Session session = new Session();
        session.setChildId(request.getChildId());
        session.setTherapistCode(request.getTherapistCode());
        session.setMode(request.getMode());
        session.setStartedAt(timeOrNow(request.getStartedAt()));
        return toResponse(sessionRepository.save(session));
    }

    public List<SessionResponse> getSessionsOfChild(Long childId) {
        return sessionRepository.findByChildIdOrderByStartedAt(childId).stream().map(this::toResponse).toList();
    }

    // The session comes from our database and the child from the Child Service.
    public SessionDetails getSession(Long id) {
        Session session = findSession(id);
        ChildAnswer answer = childClient.findChild(session.getChildId());
        String message = switch (answer.getStatus()) {
            case FOUND -> null;
            case NOT_FOUND -> "Child " + session.getChildId() + " was not found";
            case SERVICE_DOWN -> "Child data is not available now";
        };
        return new SessionDetails(toResponse(session), answer.getChild(), message);
    }

    public SessionResponse endSession(Long id, LocalDateTime endedAt) {
        Session session = findSession(id);
        checkOpen(session);
        session.setEndedAt(timeAfterStart(session, endedAt));
        return toResponse(sessionRepository.save(session));
    }

    public EventResponse addEvent(Long sessionId, EventRequest request) {
        checkResult(request);
        Session session = findSession(sessionId);
        checkOpen(session);
        SessionEvent event = new SessionEvent();
        event.setSession(session);
        event.setOccurredAt(timeAfterStart(session, request.getOccurredAt()));
        event.setRoom(request.getRoom());
        event.setSource(request.getSource());
        event.setType(request.getType());
        event.setCorrect(request.getCorrect());
        event.setResponseMs(request.getResponseMs());
        return toResponse(eventRepository.save(event));
    }

    public List<EventResponse> getEvents(Long sessionId) {
        findSession(sessionId);
        return eventRepository.findBySessionIdOrderByOccurredAtAscIdAsc(sessionId).stream()
                .map(this::toResponse).toList();
    }

    private Session findSession(Long id) {
        return sessionRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Session " + id + " was not found"));
    }

    private void checkOpen(Session session) {
        if (session.getEndedAt() != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Session " + session.getId() + " is already ended");
        }
    }

    // A supervised session needs a therapist. A home session (AUTOPILOT) has none.
    private void checkTherapist(SessionRequest request) {
        boolean supervised = request.getMode() == SessionMode.SUPERVISED;
        boolean hasTherapist = request.getTherapistCode() != null;
        if (supervised != hasTherapist) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "therapistCode is needed for SUPERVISED and not allowed for AUTOPILOT");
        }
    }

    // Only an answer is right or wrong and has a response time.
    private void checkResult(EventRequest request) {
        boolean isAnswer = request.getType() == EventType.ANSWER;
        boolean hasCorrect = request.getCorrect() != null;
        boolean hasResponseMs = request.getResponseMs() != null;
        if (hasCorrect != isAnswer || hasResponseMs != isAnswer) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "correct and responseMs are needed for ANSWER and not allowed for other types");
        }
    }

    // The headset also works when this computer is off. A record that arrives later brings its real time.
    private LocalDateTime timeOrNow(LocalDateTime time) {
        return (time == null ? LocalDateTime.now() : time).truncatedTo(ChronoUnit.SECONDS);
    }

    private LocalDateTime timeAfterStart(Session session, LocalDateTime time) {
        LocalDateTime result = timeOrNow(time);
        if (result.isBefore(session.getStartedAt())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "The time is before the start of the session: " + session.getStartedAt());
        }
        return result;
    }

    private SessionResponse toResponse(Session session) {
        Long durationMinutes = null;
        Boolean overLimit = null;
        if (session.getEndedAt() != null) {
            durationMinutes = ChronoUnit.MINUTES.between(session.getStartedAt(), session.getEndedAt());
            overLimit = durationMinutes > properties.getMaxMinutes();
        }
        return new SessionResponse(session.getId(), session.getChildId(), session.getTherapistCode(),
                session.getMode(), session.getStartedAt(), session.getEndedAt(), durationMinutes, overLimit);
    }

    private EventResponse toResponse(SessionEvent event) {
        return new EventResponse(event.getId(), event.getSession().getId(), event.getOccurredAt(),
                event.getRoom(), event.getSource(), event.getType(), event.getCorrect(), event.getResponseMs());
    }
}
