package com.example.b2.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookTicketRequest {

    @NotBlank(message = "flightNumber must not be blank")
    private String flightNumber;

    @NotBlank(message = "passengerName must not be blank")
    private String passengerName;
}

