package com.bobferrero.tickets.service;

import com.bobferrero.tickets.dao.TicketRepository;
import com.bobferrero.tickets.model.Ticket;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TicketServiceTest {

    @Mock
    private TicketRepository repository;

    @InjectMocks
    private TicketService service;

    private Ticket sampleTicket(Long id) {
        return Ticket.builder()
                .id(id)
                .summary("Fix login redirect")
                .assignee("robert")
                .status("open")
                .build();
    }

    @Test
    void getTickets_returnsAllTickets() {
        List<Ticket> expected = List.of(sampleTicket(1L), sampleTicket(2L));
        when(repository.findAll()).thenReturn(expected);

        List<Ticket> actual = service.getTickets();

        assertEquals(2, actual.size());
        assertEquals(expected, actual);
        verify(repository).findAll();
    }

    @Test
    void getTicket_whenFound_returnsTicket() {
        Ticket expected = sampleTicket(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(expected));

        Ticket actual = service.getTicket(1L);

        assertEquals(1L, actual.getId());
        assertEquals("Fix login redirect", actual.getSummary());
        verify(repository).findById(1L);
    }

    @Test
    void getTicket_whenNotFound_throwsNotFoundResponseStatusException() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> service.getTicket(99L)
        );

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        assertEquals("Ticket not found: 99", ex.getReason());
        verify(repository).findById(99L);
    }

    @Test
    void createTicket_clearsIdAndSavesTicket() {
        Ticket incoming = Ticket.builder()
                .id(42L)
                .summary("New issue")
                .assignee("robert")
                .status("open")
                .build();

        Ticket saved = sampleTicket(1L);
        when(repository.save(any(Ticket.class))).thenReturn(saved);

        Ticket result = service.createTicket(incoming);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals(null, incoming.getId());
        verify(repository).save(incoming);
    }

    @Test
    void updateTicket_whenFound_updatesFieldsAndSaves() {
        Ticket existing = sampleTicket(1L);
        Ticket updatedInput = Ticket.builder()
                .summary("Updated summary")
                .assignee("alex")
                .status("closed")
                .build();

        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);

        Ticket result = service.updateTicket(1L, updatedInput);

        assertEquals("Updated summary", result.getSummary());
        assertEquals("alex", result.getAssignee());
        assertEquals("closed", result.getStatus());
        verify(repository).findById(1L);
        verify(repository).save(existing);
    }

    @Test
    void updateTicket_whenNotFound_throwsNotFoundWithoutSaving() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> service.updateTicket(99L, sampleTicket(99L))
        );

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        assertEquals("Ticket not found: 99", ex.getReason());
        verify(repository, never()).save(any(Ticket.class));
    }

    @Test
    void deleteTicket_whenExists_deletesAndReturnsTrue() {
        when(repository.existsById(1L)).thenReturn(true);

        boolean deleted = service.deleteTicket(1L);

        assertTrue(deleted);
        verify(repository).existsById(1L);
        verify(repository).deleteById(1L);
    }

    @Test
    void deleteTicket_whenNotFound_throwsNotFoundWithoutDeleting() {
        when(repository.existsById(99L)).thenReturn(false);

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> service.deleteTicket(99L)
        );

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        assertEquals("Ticket not found: 99", ex.getReason());
        verify(repository).existsById(99L);
        verify(repository, never()).deleteById(any());
    }
}