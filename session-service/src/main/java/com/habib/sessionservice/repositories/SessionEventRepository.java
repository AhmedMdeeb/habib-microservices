package com.habib.sessionservice.repositories;

import com.habib.sessionservice.entities.SessionEvent;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SessionEventRepository extends JpaRepository<SessionEvent, Long> {

    List<SessionEvent> findBySessionIdOrderByOccurredAtAscIdAsc(Long sessionId);
}
