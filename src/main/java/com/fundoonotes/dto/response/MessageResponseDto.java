package com.fundoonotes.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// Response that only carries a message
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MessageResponseDto {
    private String message;
}
