package com.bobferrero.tickets.service;

import com.bobferrero.tickets.dao.TicketRepository;
import com.bobferrero.tickets.model.Ticket;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class TicketService {

    private final TicketRepository repository;

    public TicketService(TicketRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Ticket> getTickets() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Ticket getTicket(Long id) {
        return repository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND,
                                "Ticket not found: " + id
                        )
                );
    }

    public Ticket createTicket(Ticket ticket) {
        ticket.setId(null);
        return repository.save(ticket);
    }

    public Ticket updateTicket(Long id, Ticket updatedTicket) {

        Ticket existing = getTicket(id);

        existing.setSummary(updatedTicket.getSummary());
        existing.setAssignee(updatedTicket.getAssignee());
        existing.setStatus(updatedTicket.getStatus());

        return repository.save(existing);
    }

    public boolean deleteTicket(Long id) {

        if (!repository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Ticket not found: " + id
            );
        }

        repository.deleteById(id);

        return true;
    }
}
