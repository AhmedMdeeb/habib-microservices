package com.habib.sessionservice.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// The three possible results when the Child Service is asked for a child.
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ChildAnswer {

    public enum Status {
        FOUND, NOT_FOUND, SERVICE_DOWN
    }

    private Status status;
    private Child child;
}
