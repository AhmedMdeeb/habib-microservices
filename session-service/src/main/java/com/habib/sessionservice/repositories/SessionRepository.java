package com.habib.sessionservice.repositories;

import com.habib.sessionservice.entities.Session;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SessionRepository extends JpaRepository<Session, Long> {

    List<Session> findByChildIdOrderByStartedAt(Long childId);
}
