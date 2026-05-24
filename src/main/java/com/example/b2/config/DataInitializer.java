package com.example.b2.config;

import com.example.b2.entity.Flight;
import com.example.b2.repository.FlightRepository;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private final FlightRepository flightRepository;

    @Bean
    CommandLineRunner seedFlights() {
        return args -> {
            if (flightRepository.count() > 0) {
                return;
            }

            List<Flight> flights = List.of(
                    Flight.builder()
                            .flightNumber("VN123")
                            .departureTime(LocalDateTime.now().plusDays(2))
                            .availableSeats(20)
                            .build(),
                    Flight.builder()
                            .flightNumber("VN124")
                            .departureTime(LocalDateTime.now().plusHours(12))
                            .availableSeats(10)
                            .build(),
                    Flight.builder()
                            .flightNumber("VN125")
                            .departureTime(LocalDateTime.now().plusDays(5))
                            .availableSeats(0)
                            .build()
            );

            flightRepository.saveAll(flights);
        };
    }
}

