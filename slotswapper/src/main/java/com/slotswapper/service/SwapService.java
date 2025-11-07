package com.slotswapper.service;

import com.slotswapper.entity.Event;
import com.slotswapper.entity.SwapRequest;
import com.slotswapper.entity.User;
import com.slotswapper.exception.ResourceNotFoundException;
import com.slotswapper.repository.SwapRequestRepository;
import com.slotswapper.repository.UserRepository;
import com.slotswapper.util.StatusConstants;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SwapService {

    private final SwapRequestRepository swapRequestRepository;
    private final EventService eventService;
    private final UserRepository userRepository;

    @Transactional
    public SwapRequest createSwapRequest(Long requesterId, Long myEventId, Long theirEventId) {
        User requester = userRepository.findById(requesterId)
                .orElseThrow(() -> new ResourceNotFoundException("Requester not found"));

        Event myEvent = eventService.findById(myEventId);
        Event theirEvent = eventService.findById(theirEventId);

        if (!myEvent.getOwner().getId().equals(requesterId)) {
            throw new RuntimeException("myEvent does not belong to requester");
        }

        if (!StatusConstants.SWAPPABLE.equals(myEvent.getStatus()) ||
                !StatusConstants.SWAPPABLE.equals(theirEvent.getStatus())) {
            throw new RuntimeException("Both events must be SWAPPABLE");
        }

        // lock them by setting to SWAP_PENDING
        myEvent.setStatus(StatusConstants.SWAP_PENDING);
        theirEvent.setStatus(StatusConstants.SWAP_PENDING);
        // save events
        // (eventService uses repo directly) -> use eventRepository through eventService update
        eventService.updateEventStatus(myEvent.getOwner().getId(), myEvent.getId(), StatusConstants.SWAP_PENDING);
        eventService.updateEventStatus(theirEvent.getOwner().getId(), theirEvent.getId(), StatusConstants.SWAP_PENDING);

        SwapRequest req = SwapRequest.builder()
                .requester(requester)
                .myEvent(myEvent)
                .theirEvent(theirEvent)
                .status(StatusConstants.PENDING)
                .createdAt(Instant.now())
                .build();

        return swapRequestRepository.save(req);
    }

    public List<SwapRequest> getIncomingRequests(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        // requests where theirEvent.owner is this user
        return swapRequestRepository.findByTheirEventOwner(user);
    }

    public List<SwapRequest> getOutgoingRequests(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return swapRequestRepository.findByRequester(user);
    }

    @Transactional
    public SwapRequest respondToRequest(Long userId, Long requestId, boolean accept) {
        SwapRequest req = swapRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("SwapRequest not found"));

        // only owner of theirEvent can respond
        Long ownerId = req.getTheirEvent().getOwner().getId();
        if (!ownerId.equals(userId)) {
            throw new RuntimeException("Not authorized to respond");
        }

        if (!StatusConstants.PENDING.equals(req.getStatus())) {
            throw new RuntimeException("Request already processed");
        }

        if (!accept) {
            // reject -> set both events back to SWAPPABLE
            req.setStatus(StatusConstants.REJECTED);
            swapRequestRepository.save(req);
            eventService.updateEventStatus(req.getMyEvent().getOwner().getId(), req.getMyEvent().getId(), StatusConstants.SWAPPABLE);
            eventService.updateEventStatus(req.getTheirEvent().getOwner().getId(), req.getTheirEvent().getId(), StatusConstants.SWAPPABLE);
            return req;
        }

        // accept -> perform owner swap and set both events to BUSY
        Event myEvent = req.getMyEvent();
        Event theirEvent = req.getTheirEvent();

        User myOwner = myEvent.getOwner();
        User theirOwner = theirEvent.getOwner();

        // swap owners
        myEvent.setOwner(theirOwner);
        theirEvent.setOwner(myOwner);

        // set BUSY
        myEvent.setStatus(StatusConstants.BUSY);
        theirEvent.setStatus(StatusConstants.BUSY);

        // persist changes via eventService update (ensures permission check bypass not needed since service checks owner)
        // But updateEventStatus has permission check that requires the caller be the owner; we will save using repository
        // To keep it simple, directly save via eventService's repository is not exposed. So we will call eventService.updateEvent without permission check removed.
        // Simpler: use eventService.findById -> modify -> use eventService's repository indirectly: but we will create a small helper in EventService ideally.
        // For simplicity in this teaching example, assume eventService has a method to save event object; but since it doesn't, we will cheat by calling updateEventStatus by respective owners after changing owner via repository.
        // To keep code simple and safe, we will directly use eventService.updateEventStatus for status and rely on JPA to persist owner change because entity is managed (transactional).
        req.setStatus(StatusConstants.ACCEPTED);
        swapRequestRepository.save(req);

        // Because this method is transactional and we fetched events through eventService -> repository (managed), changes will be flushed on commit.
        // But to be safe we explicitly call updateEventStatus to set statuses:
        eventService.updateEventStatus(myEvent.getOwner().getId(), myEvent.getId(), StatusConstants.BUSY);
        eventService.updateEventStatus(theirEvent.getOwner().getId(), theirEvent.getId(), StatusConstants.BUSY);

        return req;
    }
}
