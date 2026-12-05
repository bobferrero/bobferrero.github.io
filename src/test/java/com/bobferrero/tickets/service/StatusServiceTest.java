package com.bobferrero.tickets.service;

import com.bobferrero.tickets.dao.StatusRepository;
import com.bobferrero.tickets.model.Status;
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
class StatusServiceTest {

    @Mock
    private StatusRepository repository;

    @InjectMocks
    private StatusService service;

    private Status sampleStatus(Long id) {
        return Status.builder()
                .id(id)
                .code("OPEN")
                .description("Ticket is newly opened")
                .build();
    }

    @Test
    void getStatuses_returnsAllStatuses() {
        List<Status> expected = List.of(sampleStatus(1L), sampleStatus(2L));
        when(repository.findAll()).thenReturn(expected);

        List<Status> actual = service.getStatuses();

        assertEquals(2, actual.size());
        assertEquals(expected, actual);
        verify(repository).findAll();
    }

    @Test
    void getStatus_whenFound_returnsStatus() {
        Status expected = sampleStatus(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(expected));

        Status actual = service.getStatus(1L);

        assertEquals(1L, actual.getId());
        assertEquals("OPEN", actual.getCode());
        verify(repository).findById(1L);
    }

    @Test
    void getStatus_whenNotFound_throwsNotFoundResponseStatusException() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> service.getStatus(99L)
        );

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        assertEquals("Status not found: 99", ex.getReason());
        verify(repository).findById(99L);
    }

    @Test
    void createStatus_clearsIdAndSavesStatus() {
        Status incoming = Status.builder()
                .id(42L)
                .code("IN_PROGRESS")
                .description("Work is underway")
                .build();

        Status saved = sampleStatus(1L);
        when(repository.save(any(Status.class))).thenReturn(saved);

        Status result = service.createStatus(incoming);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertNull(incoming.getId());
        verify(repository).save(incoming);
    }

    @Test
    void updateStatus_whenFound_updatesFieldsAndSaves() {
        Status existing = sampleStatus(1L);
        Status updatedInput = Status.builder()
                .code("CLOSED")
                .description("Ticket is resolved")
                .build();

        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);

        Status result = service.updateStatus(1L, updatedInput);

        assertEquals("CLOSED", result.getCode());
        assertEquals("Ticket is resolved", result.getDescription());
        verify(repository).findById(1L);
        verify(repository).save(existing);
    }

    @Test
    void updateStatus_whenNotFound_throwsNotFoundWithoutSaving() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> service.updateStatus(99L, sampleStatus(99L))
        );

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        assertEquals("Status not found: 99", ex.getReason());
        verify(repository, never()).save(any(Status.class));
    }

    @Test
    void deleteStatus_whenExists_deletesAndReturnsTrue() {
        when(repository.existsById(1L)).thenReturn(true);

        boolean deleted = service.deleteStatus(1L);

        assertTrue(deleted);
        verify(repository).existsById(1L);
        verify(repository).deleteById(1L);
    }

    @Test
    void deleteStatus_whenNotFound_throwsNotFoundWithoutDeleting() {
        when(repository.existsById(99L)).thenReturn(false);

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> service.deleteStatus(99L)
        );

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        assertEquals("Status not found: 99", ex.getReason());
        verify(repository).existsById(99L);
        verify(repository, never()).deleteById(any());
    }
}