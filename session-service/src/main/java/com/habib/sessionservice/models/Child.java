package com.habib.sessionservice.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// The answer of the Child Service. It is shown and never stored here.
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Child {

    private Long id;
    private String code;
    private Integer birthYear;
    private Integer age;
    private String gender;
    private Integer supportLevel;
    private String dialect;
}
