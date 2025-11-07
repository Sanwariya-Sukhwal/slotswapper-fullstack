package com.slotswapper.repository;

import com.slotswapper.entity.Event;
import com.slotswapper.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EventRepository extends JpaRepository<Event, Long> {
    List<Event> findByOwner(User owner);
    List<Event> findByStatusAndOwnerNot(String status, User owner);
}
