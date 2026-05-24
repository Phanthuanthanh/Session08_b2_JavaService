package com.example.b2.service;

import com.example.b2.dto.BookTicketRequest;
import com.example.b2.entity.Flight;
import com.example.b2.entity.Ticket;
import com.example.b2.exception.FlightNotFoundException;
import com.example.b2.exception.RuleViolationException;
import com.example.b2.repository.FlightRepository;
import com.example.b2.repository.TicketRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Transactional
public class TicketService {

    public static final String STATUS_BOOKED = "BOOKED";
    public static final String STATUS_CANCELED = "CANCELED";

    private final FlightRepository flightRepository;
    private final TicketRepository ticketRepository;

    public Ticket bookTicket(BookTicketRequest request) {
        Flight flight = flightRepository.findByFlightNumber(request.getFlightNumber())
                .orElseThrow(() -> new FlightNotFoundException("Flight not found: " + request.getFlightNumber()));

        if (flight.getAvailableSeats() == null || flight.getAvailableSeats() <= 0) {
            throw new IllegalStateException("No available seats for flight: " + flight.getFlightNumber());
        }

        flight.setAvailableSeats(flight.getAvailableSeats() - 1);
        flightRepository.save(flight);

        Ticket ticket = Ticket.builder()
                .passengerName(request.getPassengerName())
                .flightId(flight.getId())
                .status(STATUS_BOOKED)
                .build();

        return ticketRepository.save(ticket);
    }

    public Ticket cancelTicket(Long ticketId) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new IllegalArgumentException("Ticket not found: " + ticketId));

        if (STATUS_CANCELED.equalsIgnoreCase(ticket.getStatus())) {
            throw new RuleViolationException("Ticket has already been canceled: " + ticketId);
        }

        Flight flight = flightRepository.findById(ticket.getFlightId())
                .orElseThrow(() -> new FlightNotFoundException("Flight not found for ticket: " + ticketId));

        ticket.setStatus(STATUS_CANCELED);
        flight.setAvailableSeats((flight.getAvailableSeats() == null ? 0 : flight.getAvailableSeats()) + 1);

        flightRepository.save(flight);
        return ticketRepository.save(ticket);
    }
}

