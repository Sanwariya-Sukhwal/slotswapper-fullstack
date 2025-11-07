package com.slotswapper.dto;

import lombok.*;
import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EventResponseDTO {
    private Long id;
    private String title;
    private Instant startTime;
    private Instant endTime;
    private String status;
    private Long userId;
}
