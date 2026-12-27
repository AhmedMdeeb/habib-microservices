package com.habib.apigateway.controllers;

import com.habib.apigateway.models.ErrorBody;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

// The gateway sends a request here when the service behind it does not answer.
// @RequestMapping and not @GetMapping, because POST and PUT requests come here too.
@RestController
@ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
public class FallbackController {

    @RequestMapping("/childservicefallback")
    public ErrorBody childServiceFallback() {
        return new ErrorBody(503, "Service Unavailable", "Child Service is not available now");
    }

    @RequestMapping("/sessionservicefallback")
    public ErrorBody sessionServiceFallback() {
        return new ErrorBody(503, "Service Unavailable", "Session Service is not available now");
    }
}
