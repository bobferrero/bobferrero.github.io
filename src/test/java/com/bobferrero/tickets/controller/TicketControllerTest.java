package com.bobferrero.tickets.controller;

import com.bobferrero.tickets.model.Ticket;
import com.bobferrero.tickets.service.TicketService;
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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TicketController.class)
@Import(AdviceController.class)
class TicketControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private TicketService service;

    // --- 401 Unauthorized checks ---

    @Test
    @WithAnonymousUser
    void getTickets_whenUnauthenticated_returns401() throws Exception {
        mockMvc.perform(get("/api/v3/ticket"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithAnonymousUser
    void post_whenUnauthenticated_returns401() throws Exception {
        mockMvc.perform(post("/api/v3/ticket")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnauthorized());
    }

    // --- 404 Not Found checks (NotFoundException -> AdviceController) ---

    @Test
    @WithMockUser
    void getTicket_whenNotFound_returns404WithBody() throws Exception {
        when(service.getTicket(999L)).thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND,"Ticket 999 not found"));

        mockMvc.perform(get("/api/v3/ticket/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Ticket 999 not found"));
    }

    @Test
    @WithMockUser
    void delete_whenNotFound_returns404WithBody() throws Exception {
        doThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Ticket 999 not found"))
                .when(service).deleteTicket(999L);

        mockMvc.perform(delete("/api/v3/ticket/999")
                        .with(csrf()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    // --- 400 Bad Request checks (Exception / validation -> AdviceController) ---

    @Test
    @WithMockUser
    void getTicket_withInvalidId_returns400WithBody() throws Exception {
        mockMvc.perform(get("/api/v3/ticket/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @WithMockUser
    void post_whenRequestBodyValidatedFails_returns400WithBody() throws Exception {
        mockMvc.perform(post("/api/v3/ticket")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @WithMockUser
    void put_whenServiceThrowsException_returns400WithBody() throws Exception {
        when(service.updateTicket(eq(1L), any(Ticket.class)))
                .thenThrow(new IllegalArgumentException("Invalid ticket update"));

        mockMvc.perform(put("/api/v3/ticket/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Ticket.builder().id(1L).assignee("robert").status("open").summary("hi").build())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Invalid ticket update"));
    }
}