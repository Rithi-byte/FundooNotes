package com.fundoonotes.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/*
Implement NoteService and NoteController for create and read operations.
*/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class NoteRequestDto {

    @NotBlank(message = "Title is required")
    @Size(max = 200, message = "Title can have at most 200 characters")
    private String title;

    @Size(max = 5000, message = "Description can have at most 5000 characters")
    private String description;

    // Optional, for example #fff475
    @Pattern(regexp = "^#[0-9a-fA-F]{6}$", message = "Color must look like #ffffff")
    private String color;
}
