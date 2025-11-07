package com.slotswapper.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SwapRequestDto {
    @NotNull
    private Long myEventId;     // the event id of requester (their own event)
    @NotNull
    private Long theirEventId;  // the event id being requested
}
