package com.habib.sessionservice.models;

import com.habib.sessionservice.entities.EventSource;
import com.habib.sessionservice.entities.EventType;
import com.habib.sessionservice.entities.Room;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EventResponse {

    private Long id;
    private Long sessionId;
    private LocalDateTime occurredAt;
    private Room room;
    private EventSource source;
    private EventType type;
    private Boolean correct;
    private Integer responseMs;
}
