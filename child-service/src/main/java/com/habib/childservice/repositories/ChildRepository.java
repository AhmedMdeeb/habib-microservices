package com.habib.childservice.repositories;

import com.habib.childservice.entities.Child;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ChildRepository extends JpaRepository<Child, Long> {

    boolean existsByCode(String code);
}
