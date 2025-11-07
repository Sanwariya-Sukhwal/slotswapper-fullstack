package com.slotswapper.repository;

import com.slotswapper.entity.SwapRequest;
import com.slotswapper.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SwapRequestRepository extends JpaRepository<SwapRequest, Long> {
    List<SwapRequest> findByRequester(User requester);
    List<SwapRequest> findByTheirEventOwner(User owner);
    List<SwapRequest> findByTheirEventOwnerAndStatus(User owner, String status);
}
