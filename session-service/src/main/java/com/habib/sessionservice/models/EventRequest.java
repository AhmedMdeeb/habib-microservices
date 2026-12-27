package com.habib.sessionservice.models;

import com.habib.sessionservice.entities.EventSource;
import com.habib.sessionservice.entities.EventType;
import com.habib.sessionservice.entities.Room;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.PositiveOrZero;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EventRequest {

    @NotNull
    private Room room;

    @NotNull
    private EventSource source;

    @NotNull
    private EventType type;

    // Only for ANSWER.
    private Boolean correct;

    // Only for ANSWER.
    @PositiveOrZero
    private Integer responseMs;

    // Only for a record that arrives later. Empty means now.
    @PastOrPresent
    private LocalDateTime occurredAt;
}
