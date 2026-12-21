package com.fundoonotes.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LabelRequestDto {

    @NotBlank(message = "Label name is required")
    @Size(max = 50, message = "Label name can have at most 50 characters")
    private String name;
}
