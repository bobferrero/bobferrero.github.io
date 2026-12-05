package com.bobferrero.tickets.controller;

import com.bobferrero.tickets.model.Status;
import com.bobferrero.tickets.service.StatusService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(StatusController.class)
@Import(AdviceController.class)
class StatusControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private StatusService service;

    private Status validStatus() {
        return Status.builder()
                .id(1L)
                .code("OPEN")
                .description("Ticket is newly opened")
                .build();
    }

    // --- Happy-path CRUD checks ---

    @Test
    @WithMockUser
    void getStatuses_returnsListOfStatuses() throws Exception {
        when(service.getStatuses()).thenReturn(List.of(validStatus()));

        mockMvc.perform(get("/api/v3/status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].code").value("OPEN"));

        verify(service).getStatuses();
    }

    @Test
    @WithMockUser
    void getStatus_returnsSingleStatus() throws Exception {
        when(service.getStatus(1L)).thenReturn(validStatus());

        mockMvc.perform(get("/api/v3/status/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description").value("Ticket is newly opened"));

        verify(service).getStatus(1L);
    }

    @Test
    @WithMockUser
    void post_createsStatusAndReturns201() throws Exception {
        Status payload = Status.builder()
                .code("IN_PROGRESS")
                .description("Work is underway")
                .build();

        when(service.createStatus(any(Status.class))).thenReturn(validStatus());

        mockMvc.perform(post("/api/v3/status")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));

        verify(service).createStatus(any(Status.class));
    }

    @Test
    @WithMockUser
    void put_updatesStatusAndReturns200() throws Exception {
        Status payload = Status.builder()
                .code("CLOSED")
                .description("Ticket is resolved")
                .build();

        when(service.updateStatus(eq(1L), any(Status.class))).thenReturn(validStatus());

        mockMvc.perform(put("/api/v3/status/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isOk());

        verify(service).updateStatus(eq(1L), any(Status.class));
    }

    @Test
    @WithMockUser
    void delete_deletesStatusAndReturns204() throws Exception {
        mockMvc.perform(delete("/api/v3/status/1")
                        .with(csrf()))
                .andExpect(status().isNoContent());

        verify(service).deleteStatus(1L);
    }

    // --- 401 Unauthorized checks ---

    @Test
    @WithAnonymousUser
    void getStatuses_whenUnauthenticated_returns401() throws Exception {
        mockMvc.perform(get("/api/v3/status"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithAnonymousUser
    void post_whenUnauthenticated_returns401() throws Exception {
        mockMvc.perform(post("/api/v3/status")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validStatus())))
                .andExpect(status().isUnauthorized());
    }

    // --- 404 Not Found checks (ResponseStatusException -> AdviceController) ---

    @Test
    @WithMockUser
    void getStatus_whenNotFound_returns404WithBody() throws Exception {
        when(service.getStatus(999L))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Status 999 not found"));

        mockMvc.perform(get("/api/v3/status/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Status 999 not found"));
    }

    @Test
    @WithMockUser
    void delete_whenNotFound_returns404WithBody() throws Exception {
        doThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Status 999 not found"))
                .when(service).deleteStatus(999L);

        mockMvc.perform(delete("/api/v3/status/999")
                        .with(csrf()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Status 999 not found"));
    }

    // --- 400 Bad Request checks (validation / bad input / service Exception) ---

    @Test
    @WithMockUser
    void getStatus_withInvalidId_returns400WithBody() throws Exception {
        mockMvc.perform(get("/api/v3/status/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @WithMockUser
    void post_whenCodeExceedsMaxSize_returns400WithBody() throws Exception {
        Status invalid = Status.builder()
                .code("THIS_STATUS_CODE_IS_LONGER_THAN_TWENTY_CHARS")
                .description("Too long code")
                .build();

        mockMvc.perform(post("/api/v3/status")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @WithMockUser
    void put_whenServiceThrowsException_returns400WithBody() throws Exception {
        when(service.updateStatus(eq(1L), any(Status.class)))
                .thenThrow(new IllegalArgumentException("Invalid status update"));

        mockMvc.perform(put("/api/v3/status/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validStatus())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Invalid status update"));
    }
}