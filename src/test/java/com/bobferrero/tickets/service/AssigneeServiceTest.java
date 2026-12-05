package com.bobferrero.tickets.service;

import com.bobferrero.tickets.dao.AssigneeRepository;
import com.bobferrero.tickets.model.Assignee;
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
class AssigneeServiceTest {

    @Mock
    private AssigneeRepository repository;

    @InjectMocks
    private AssigneeService service;

    private Assignee sampleAssignee(Long id) {
        return Assignee.builder()
                .id(id)
                .name("Robert Ferrero")
                .email("robert@example.com")
                .build();
    }

    @Test
    void getAssignees_returnsAllAssignees() {
        List<Assignee> expected = List.of(sampleAssignee(1L), sampleAssignee(2L));
        when(repository.findAll()).thenReturn(expected);

        List<Assignee> actual = service.getAssignees();

        assertEquals(2, actual.size());
        assertEquals(expected, actual);
        verify(repository).findAll();
    }

    @Test
    void getAssignee_whenFound_returnsAssignee() {
        Assignee expected = sampleAssignee(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(expected));

        Assignee actual = service.getAssignee(1L);

        assertEquals(1L, actual.getId());
        assertEquals("Robert Ferrero", actual.getName());
        assertEquals("robert@example.com", actual.getEmail());
        verify(repository).findById(1L);
    }

    @Test
    void getAssignee_whenNotFound_throwsNotFoundResponseStatusException() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> service.getAssignee(99L)
        );

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        assertEquals("Assignee not found: 99", ex.getReason());
        verify(repository).findById(99L);
    }

    @Test
    void createAssignee_clearsIdAndSavesAssignee() {
        Assignee incoming = Assignee.builder()
                .id(42L)
                .name("Alex Rivera")
                .email("alex@example.com")
                .build();

        Assignee saved = sampleAssignee(1L);
        when(repository.save(any(Assignee.class))).thenReturn(saved);

        Assignee result = service.createAssignee(incoming);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertNull(incoming.getId());
        verify(repository).save(incoming);
    }

    @Test
    void updateAssignee_whenFound_updatesFieldsAndSaves() {
        Assignee existing = sampleAssignee(1L);
        Assignee updatedInput = Assignee.builder()
                .name("Updated Name")
                .email("updated@example.com")
                .build();

        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);

        Assignee result = service.updateAssignee(1L, updatedInput);

        assertEquals("Updated Name", result.getName());
        assertEquals("updated@example.com", result.getEmail());
        verify(repository).findById(1L);
        verify(repository).save(existing);
    }

    @Test
    void updateAssignee_whenNotFound_throwsNotFoundWithoutSaving() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> service.updateAssignee(99L, sampleAssignee(99L))
        );

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        assertEquals("Assignee not found: 99", ex.getReason());
        verify(repository, never()).save(any(Assignee.class));
    }

    @Test
    void deleteAssignee_whenExists_deletesAndReturnsTrue() {
        when(repository.existsById(1L)).thenReturn(true);

        boolean deleted = service.deleteAssignee(1L);

        assertTrue(deleted);
        verify(repository).existsById(1L);
        verify(repository).deleteById(1L);
    }

    @Test
    void deleteAssignee_whenNotFound_throwsNotFoundWithoutDeleting() {
        when(repository.existsById(99L)).thenReturn(false);

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> service.deleteAssignee(99L)
        );

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        assertEquals("Assignee not found: 99", ex.getReason());
        verify(repository).existsById(99L);
        verify(repository, never()).deleteById(any());
    }
}