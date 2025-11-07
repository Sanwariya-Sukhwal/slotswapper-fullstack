package com.slotswapper.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;
import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EventRequest {
    @NotBlank
    private String title;

    private Instant startTime;
    private Instant endTime;

    // optional: status can be set from frontend, else default BUSY
    private String status;
}
