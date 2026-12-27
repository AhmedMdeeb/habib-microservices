package com.habib.sessionservice.controllers;

import com.habib.sessionservice.models.EndRequest;
import com.habib.sessionservice.models.EventRequest;
import com.habib.sessionservice.models.EventResponse;
import com.habib.sessionservice.models.SessionDetails;
import com.habib.sessionservice.models.SessionRequest;
import com.habib.sessionservice.models.SessionResponse;
import com.habib.sessionservice.services.SessionService;
import jakarta.validation.Valid;
import java.net.URI;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/sessions")
public class SessionController {

    @Autowired
    private SessionService sessionService;

    @PostMapping
    public ResponseEntity<SessionResponse> startSession(@Valid @RequestBody SessionRequest request) {
        SessionResponse session = sessionService.startSession(request);
        return ResponseEntity.created(URI.create("/sessions/" + session.getId())).body(session);
    }

    @GetMapping
    public List<SessionResponse> getSessionsOfChild(@RequestParam Long childId) {
        return sessionService.getSessionsOfChild(childId);
    }

    @GetMapping("/{id}")
    public SessionDetails getSession(@PathVariable Long id) {
        return sessionService.getSession(id);
    }

    // The body is optional. Without it the session ends now.
    @PutMapping("/{id}/end")
    public SessionResponse endSession(@PathVariable Long id,
            @Valid @RequestBody(required = false) EndRequest request) {
        LocalDateTime endedAt = request == null ? null : request.getEndedAt();
        return sessionService.endSession(id, endedAt);
    }

    @PostMapping("/{id}/events")
    @ResponseStatus(HttpStatus.CREATED)
    public EventResponse addEvent(@PathVariable Long id, @Valid @RequestBody EventRequest request) {
        return sessionService.addEvent(id, request);
    }

    @GetMapping("/{id}/events")
    public List<EventResponse> getEvents(@PathVariable Long id) {
        return sessionService.getEvents(id);
    }
}
