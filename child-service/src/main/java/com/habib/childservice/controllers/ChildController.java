package com.habib.childservice.controllers;

import com.habib.childservice.models.ChildRequest;
import com.habib.childservice.models.ChildResponse;
import com.habib.childservice.services.ChildService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/children")
public class ChildController {

    @Autowired
    private ChildService childService;

    @PostMapping
    public ResponseEntity<ChildResponse> createChild(@Valid @RequestBody ChildRequest request) {
        ChildResponse child = childService.createChild(request);
        return ResponseEntity.created(URI.create("/children/" + child.getId())).body(child);
    }

    @GetMapping
    public List<ChildResponse> getChildren() {
        return childService.getChildren();
    }

    @GetMapping("/{id}")
    public ChildResponse getChild(@PathVariable Long id) {
        return childService.getChild(id);
    }
}
