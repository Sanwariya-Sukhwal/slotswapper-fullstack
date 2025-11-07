package com.slotswapper.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "swap_requests")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SwapRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // user who initiated the request
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "requester_id")
    private User requester;

    // the requester’s event offered
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "my_event_id")
    private Event myEvent;

    // the event requested from other user
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "their_event_id")
    private Event theirEvent;

    private String status; // PENDING, ACCEPTED, REJECTED

    private Instant createdAt;
}
