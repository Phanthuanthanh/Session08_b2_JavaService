package com.example.b2;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.b2.entity.Flight;
import com.example.b2.entity.Ticket;
import com.example.b2.repository.ErrorLogRepository;
import com.example.b2.repository.FlightRepository;
import com.example.b2.repository.TicketRepository;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class TicketControllerIntegrationTest {

    @Autowired
    private ErrorLogRepository errorLogRepository;

    @LocalServerPort
    private int port;

    @Autowired
    private FlightRepository flightRepository;

    @Autowired
    private TicketRepository ticketRepository;


    private String baseUrl() {
        return "http://localhost:" + port;
    }

    private HttpResponse<String> postJson(String path, String body) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl() + path))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8))
                .build();
        return HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }

    @Test
    void bookTicket_shouldTrimAndUppercasePassengerName() throws Exception {
        HttpResponse<String> response = postJson("/api/tickets/book",
                "{" +
                        "\"flightNumber\":\"VN123\"," +
                        "\"passengerName\":\" john doe \"" +
                        "}");

        assertThat(response.statusCode()).isEqualTo(201);
        assertThat(response.body()).contains("\"passengerName\":\"JOHN DOE\"");
        assertThat(response.body()).contains("\"status\":\"BOOKED\"");
    }

    @Test
    void cancelTicket_shouldBeBlockedWhenDepartureIsLessThan24Hours() throws Exception {
        Flight flight = flightRepository.findByFlightNumber("VN124").orElseThrow();
        Ticket ticket = ticketRepository.save(Ticket.builder()
                .passengerName("TEST USER")
                .flightId(flight.getId())
                .status("BOOKED")
                .build());

        HttpResponse<String> response = postJson("/api/tickets/cancel/" + ticket.getId(), "");

        assertThat(response.statusCode()).isEqualTo(400);
        assertThat(response.body()).contains("24 hours");
    }

    @Test
    void missingFlight_shouldReturn404AndLogError() throws Exception {
        long beforeCount = errorLogRepository.count();

        HttpResponse<String> response = postJson("/api/tickets/book",
                "{" +
                        "\"flightNumber\":\"NO_FLIGHT\"," +
                        "\"passengerName\":\"john doe\"" +
                        "}");

        assertThat(response.statusCode()).isEqualTo(404);
        assertThat(response.body()).contains("Flight not found");

        long afterCount = errorLogRepository.count();
        org.junit.jupiter.api.Assertions.assertEquals(beforeCount + 1, afterCount);
    }
}

