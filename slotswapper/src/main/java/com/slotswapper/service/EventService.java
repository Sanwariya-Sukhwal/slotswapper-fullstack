package com.slotswapper.service;

import com.slotswapper.dto.EventRequest;
import com.slotswapper.entity.Event;
import com.slotswapper.entity.User;
import com.slotswapper.exception.ResourceNotFoundException;
import com.slotswapper.repository.EventRepository;
import com.slotswapper.repository.UserRepository;
import com.slotswapper.util.StatusConstants;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EventService {

    private final EventRepository eventRepository;
    private final UserRepository userRepository;

    // Create new event
    public Event createEvent(Long userId, EventRequest req) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Event e = Event.builder()
                .title(req.getTitle())
                .startTime(req.getStartTime())
                .endTime(req.getEndTime())
                .owner(user)
                .status(req.getStatus() == null ? StatusConstants.BUSY : req.getStatus())
                .build();

        return eventRepository.save(e);
    }

    // Get all events of a user
    public List<Event> getEventsForUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return eventRepository.findByOwner(user);
    }

    // Update status of an event
    public Event updateEventStatus(Long userId, Long eventId, String status) {
        Event e = findById(eventId); // helper method
        if (!e.getOwner().getId().equals(userId)) {
            throw new RuntimeException("Not allowed");
        }
        e.setStatus(status);
        return eventRepository.save(e);
    }

    // Update event details (title, time, status)
    public Event updateEvent(Long userId, Long eventId, EventRequest req) {
        Event e = findById(eventId);
        if (!e.getOwner().getId().equals(userId)) {
            throw new RuntimeException("Not allowed");
        }

        e.setTitle(req.getTitle());
        e.setStartTime(req.getStartTime());
        e.setEndTime(req.getEndTime());
        if (req.getStatus() != null) {
            e.setStatus(req.getStatus());
        }

        return eventRepository.save(e);
    }

    // Delete an event
    public void deleteEvent(Long userId, Long eventId) {
        Event e = findById(eventId);
        if (!e.getOwner().getId().equals(userId)) {
            throw new RuntimeException("Not allowed");
        }
        eventRepository.delete(e);
    }

    // Get all swappable slots for marketplace
    public List<Event> getSwappableSlotsForUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return eventRepository.findByStatusAndOwnerNot(StatusConstants.SWAPPABLE, user);
    }

    // Helper method: find event by id
    public Event findById(Long eventId) {
        return eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found"));
    }
}
