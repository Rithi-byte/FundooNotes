package com.fundoonotes.dto.request;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/*
Introduce search and reminder persistence.
*/
// Example: {"reminder": "2027-01-15T09:30:00"}
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReminderRequestDto {

    @NotNull(message = "Reminder date and time is required")
    @Future(message = "Reminder must be in the future")
    private LocalDateTime reminder;
}
