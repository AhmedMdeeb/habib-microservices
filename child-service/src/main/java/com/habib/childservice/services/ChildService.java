package com.habib.childservice.services;

import com.habib.childservice.entities.Child;
import com.habib.childservice.models.ChildRequest;
import com.habib.childservice.models.ChildResponse;
import com.habib.childservice.repositories.ChildRepository;
import java.time.LocalDateTime;
import java.time.Year;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ChildService {

    @Autowired
    private ChildRepository childRepository;

    public ChildResponse createChild(ChildRequest request) {
        if (childRepository.existsByCode(request.getCode())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Code " + request.getCode() + " is already used");
        }
        Child child = new Child();
        child.setCode(request.getCode());
        child.setBirthYear(request.getBirthYear().getValue());
        child.setGender(request.getGender());
        child.setSupportLevel(request.getSupportLevel());
        child.setDialect(request.getDialect());
        child.setCreatedAt(LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS));
        return toResponse(childRepository.save(child));
    }

    public List<ChildResponse> getChildren() {
        return childRepository.findAll().stream().map(this::toResponse).toList();
    }

    public ChildResponse getChild(Long id) {
        return childRepository.findById(id).map(this::toResponse)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Child " + id + " was not found"));
    }

    // The age is calculated at every read, so it is never out of date.
    private ChildResponse toResponse(Child child) {
        int age = Year.now().getValue() - child.getBirthYear();
        return new ChildResponse(child.getId(), child.getCode(), child.getBirthYear(), age,
                child.getGender(), child.getSupportLevel(), child.getDialect(), child.getCreatedAt());
    }
}
