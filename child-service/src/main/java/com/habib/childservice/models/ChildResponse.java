package com.habib.childservice.models;

import com.habib.childservice.entities.Gender;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ChildResponse {

    private Long id;
    private String code;
    private Integer birthYear;
    private Integer age;
    private Gender gender;
    private Integer supportLevel;
    private String dialect;
    private LocalDateTime createdAt;
}
