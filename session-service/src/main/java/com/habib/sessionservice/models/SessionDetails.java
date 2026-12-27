package com.habib.sessionservice.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// The session from this service together with the child from the Child Service.
@Data
@AllArgsConstructor
@NoArgsConstructor
public class SessionDetails {

    private SessionResponse session;
    private Child child;
    private String message;
}
