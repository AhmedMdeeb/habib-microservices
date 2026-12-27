package com.habib.childservice.models;

import com.habib.childservice.entities.Gender;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.Year;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ChildRequest {

    // The pattern also makes sure that nobody writes a name here.
    @NotNull
    @Pattern(regexp = "[A-Z]{2}-[0-9]{3,6}", message = "must look like HB-001")
    private String code;

    @NotNull
    @PastOrPresent
    private Year birthYear;

    @NotNull
    private Gender gender;

    @NotNull
    @Min(1)
    @Max(3)
    private Integer supportLevel;

    @NotBlank
    @Size(max = 40)
    private String dialect;
}
