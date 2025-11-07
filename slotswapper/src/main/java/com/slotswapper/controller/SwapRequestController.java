package com.slotswapper.controller;

import com.slotswapper.dto.SwapRequestDto;
import com.slotswapper.entity.SwapRequest;
import com.slotswapper.service.SwapService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


import java.util.List;

@RestController
@RequestMapping("/api/swap")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173")
public class SwapRequestController {

    private final SwapService swapService;

    @PostMapping("/request")
    public ResponseEntity<SwapRequest> createRequest(@RequestHeader("X-USER-ID") Long userId,
                                                     @Valid @RequestBody SwapRequestDto dto) {
        SwapRequest req = swapService.createSwapRequest(userId, dto.getMyEventId(), dto.getTheirEventId());
        return ResponseEntity.ok(req);
    }

    @GetMapping("/incoming")
    public ResponseEntity<List<SwapRequest>> incoming(@RequestHeader("X-USER-ID") Long userId) {
        return ResponseEntity.ok(swapService.getIncomingRequests(userId));
    }

    @GetMapping("/outgoing")
    public ResponseEntity<List<SwapRequest>> outgoing(@RequestHeader("X-USER-ID") Long userId) {
        return ResponseEntity.ok(swapService.getOutgoingRequests(userId));
    }

    @PostMapping("/response/{requestId}")
    public ResponseEntity<SwapRequest> respond(@RequestHeader("X-USER-ID") Long userId,
                                               @PathVariable Long requestId,
                                               @RequestParam boolean accept) {
        SwapRequest resp = swapService.respondToRequest(userId, requestId, accept);
        return ResponseEntity.ok(resp);
    }
}
