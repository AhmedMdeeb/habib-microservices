package com.habib.sessionservice.models;

import com.habib.sessionservice.entities.SessionMode;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SessionResponse {

    private Long id;
    private Long childId;
    private String therapistCode;
    private SessionMode mode;
    private LocalDateTime startedAt;
    private LocalDateTime endedAt;

    // Calculated, not stored. Empty while the session is open.
    private Long durationMinutes;
    private Boolean overLimit;
}
