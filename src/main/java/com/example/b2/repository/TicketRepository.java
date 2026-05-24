package com.example.b2.repository;

import com.example.b2.entity.Ticket;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    Optional<Ticket> findByFlightId(Long flightId);

    @Query("select timestampdiff(hour, current_timestamp, f.departureTime) from Flight f where f.id = :flightId")
    Integer findHoursUntilDeparture(@Param("flightId") Long flightId);
}

