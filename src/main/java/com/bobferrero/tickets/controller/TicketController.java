package com.bobferrero.tickets.controller;

import com.bobferrero.tickets.model.Ticket;
import com.bobferrero.tickets.service.TicketService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@AllArgsConstructor
@RequestMapping("/api/v3/ticket")
@RestController
public class TicketController {

    private final TicketService service;

    @GetMapping
    public List<Ticket> getTickets() {
        return service.getTickets();
    }

    @GetMapping("{id}")
    public Ticket getTicket(@PathVariable Long id) {
        return service.getTicket(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Ticket post(@Valid @RequestBody Ticket ticket) {
        return service.createTicket(ticket);
    }

    @PutMapping("{id}")
    public Ticket put(@PathVariable Long id, @Valid @RequestBody Ticket ticket) {
        return service.updateTicket(id, ticket);
    }

    @DeleteMapping("{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.deleteTicket(id);
    }
}
