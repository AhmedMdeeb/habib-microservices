package com.habib.sessionservice.services;

import com.habib.sessionservice.models.Child;
import com.habib.sessionservice.models.ChildAnswer;
import com.habib.sessionservice.models.ChildAnswer.Status;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

// The only class that talks to the Child Service.
@Service
@Slf4j
public class ChildClient {

    @Autowired
    private RestTemplate restTemplate;

    @CircuitBreaker(name = "childService", fallbackMethod = "childServiceDown")
    public ChildAnswer findChild(Long childId) {
        try {
            // child-service is the name in the registry, not an address.
            Child child = restTemplate.getForObject("http://child-service/children/{id}", Child.class, childId);
            return new ChildAnswer(Status.FOUND, child);
        } catch (HttpClientErrorException.NotFound notFound) {
            // The service works, only this child does not exist. This is not a failure for the circuit breaker.
            return new ChildAnswer(Status.NOT_FOUND, null);
        }
    }

    // The fallback: the call failed, took too long, or the circuit is open.
    private ChildAnswer childServiceDown(Long childId, Exception cause) {
        log.warn("No answer from the Child Service: {}", cause.getMessage());
        return new ChildAnswer(Status.SERVICE_DOWN, null);
    }
}
