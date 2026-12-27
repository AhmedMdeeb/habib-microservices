package com.habib.sessionservice.models;

import jakarta.validation.constraints.PastOrPresent;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EndRequest {

    // Only for a record that arrives later. Empty means now.
    @PastOrPresent
    private LocalDateTime endedAt;
}
