package com.example.b2.aspect;

import com.example.b2.entity.Flight;
import com.example.b2.entity.Ticket;
import com.example.b2.exception.RuleViolationException;
import com.example.b2.repository.FlightRepository;
import com.example.b2.repository.TicketRepository;
import java.time.Duration;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

@Aspect
@Component
@RequiredArgsConstructor
public class BusinessRuleAspect {

    private final TicketRepository ticketRepository;
    private final FlightRepository flightRepository;

    @Before("execution(* com.example.b2.service.TicketService.cancelTicket(..)) && args(ticketId)")
    public void blockLateCancellation(JoinPoint joinPoint, Long ticketId) {
        ticketRepository.findById(ticketId).ifPresent(ticket -> {
            Flight flight = flightRepository.findById(ticket.getFlightId()).orElse(null);
            if (flight != null && flight.getDepartureTime() != null) {
                long hoursUntilDeparture = Duration.between(java.time.LocalDateTime.now(), flight.getDepartureTime()).toHours();
                if (hoursUntilDeparture < 24) {
                    throw new RuleViolationException("Cancellation is blocked within 24 hours of departure for ticket: " + ticketId);
                }
            }
        });
    }
}

