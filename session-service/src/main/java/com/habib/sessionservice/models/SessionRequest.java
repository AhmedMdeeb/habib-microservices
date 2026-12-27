package com.habib.sessionservice.models;

import com.habib.sessionservice.entities.SessionMode;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SessionRequest {

    @NotNull
    private Long childId;

    @Pattern(regexp = "\\S{1,20}", message = "must have 1 to 20 characters and no spaces")
    private String therapistCode;

    @NotNull
    private SessionMode mode;

    // Only for a record that arrives later. Empty means now.
    @PastOrPresent
    private LocalDateTime startedAt;
}
