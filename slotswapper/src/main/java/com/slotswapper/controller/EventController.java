package com.slotswapper.controller;

import com.slotswapper.dto.EventRequest;
import com.slotswapper.entity.Event;
import com.slotswapper.service.EventService;
import com.slotswapper.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;



@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173")
public class EventController {

    private final EventService eventService;
    private final AuthService authService;

    // Create event
    @PostMapping
    public ResponseEntity<Event> createEvent(
            @RequestHeader("X-USER-ID") Long userId,
            @Valid @RequestBody EventRequest req) {
        Event e = eventService.createEvent(userId, req);
        return ResponseEntity.ok(e);
    }

    // Get my events
    @GetMapping("/me")
    public ResponseEntity<List<Event>> myEvents(@RequestHeader("X-USER-ID") Long userId) {
        return ResponseEntity.ok(eventService.getEventsForUser(userId));
    }

    // Update event status (e.g., make swappable)
    @PatchMapping("/{id}/status")
    public ResponseEntity<Event> updateStatus(@RequestHeader("X-USER-ID") Long userId,
                                              @PathVariable Long id,
                                              @RequestParam String status) {
        Event e = eventService.updateEventStatus(userId, id, status);
        return ResponseEntity.ok(e);
    }

    // Update event (title/time)
    @PutMapping("/{id}")
    public ResponseEntity<Event> updateEvent(@RequestHeader("X-USER-ID") Long userId,
                                             @PathVariable Long id,
                                             @Valid @RequestBody EventRequest req) {
        return ResponseEntity.ok(eventService.updateEvent(userId, id, req));
    }

    // Delete
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteEvent(@RequestHeader("X-USER-ID") Long userId,
                                         @PathVariable Long id) {
        eventService.deleteEvent(userId, id);
        return ResponseEntity.ok().build();
    }

    // Marketplace: get all swappable slots from other users
    @GetMapping("/swappable")
    public ResponseEntity<List<Event>> swappable(@RequestHeader("X-USER-ID") Long userId) {
        return ResponseEntity.ok(eventService.getSwappableSlotsForUser(userId));
    }
}
