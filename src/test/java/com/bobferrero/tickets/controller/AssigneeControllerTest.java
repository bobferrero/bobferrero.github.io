package com.bobferrero.tickets.controller;

import com.bobferrero.tickets.model.Assignee;
import com.bobferrero.tickets.service.AssigneeService;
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

@WebMvcTest(AssigneeController.class)
@Import(AdviceController.class)
class AssigneeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private AssigneeService service;

    private Assignee validAssignee() {
        return Assignee.builder()
                .id(1L)
                .name("Robert Ferrero")
                .email("robert@example.com")
                .build();
    }

    // --- Happy-path CRUD checks ---

    @Test
    @WithMockUser
    void getAssignees_returnsListOfAssignees() throws Exception {
        when(service.getAssignees()).thenReturn(List.of(validAssignee()));

        mockMvc.perform(get("/api/v3/assignee"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Robert Ferrero"));

        verify(service).getAssignees();
    }

    @Test
    @WithMockUser
    void getAssignee_returnsSingleAssignee() throws Exception {
        when(service.getAssignee(1L)).thenReturn(validAssignee());

        mockMvc.perform(get("/api/v3/assignee/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("robert@example.com"));

        verify(service).getAssignee(1L);
    }

    @Test
    @WithMockUser
    void post_createsAssigneeAndReturns201() throws Exception {
        Assignee payload = Assignee.builder()
                .name("Robert Ferrero")
                .email("robert@example.com")
                .build();

        when(service.createAssignee(any(Assignee.class))).thenReturn(validAssignee());

        mockMvc.perform(post("/api/v3/assignee")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));

        verify(service).createAssignee(any(Assignee.class));
    }

    @Test
    @WithMockUser
    void put_updatesAssigneeAndReturns200() throws Exception {
        Assignee payload = Assignee.builder()
                .name("Updated Name")
                .email("updated@example.com")
                .build();

        when(service.updateAssignee(eq(1L), any(Assignee.class))).thenReturn(validAssignee());

        mockMvc.perform(put("/api/v3/assignee/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isOk());

        verify(service).updateAssignee(eq(1L), any(Assignee.class));
    }

    @Test
    @WithMockUser
    void delete_deletesAssigneeAndReturns204() throws Exception {
        mockMvc.perform(delete("/api/v3/assignee/1")
                        .with(csrf()))
                .andExpect(status().isNoContent());

        verify(service).deleteAssignee(1L);
    }

    // --- 401 Unauthorized checks ---

    @Test
    @WithAnonymousUser
    void getAssignees_whenUnauthenticated_returns401() throws Exception {
        mockMvc.perform(get("/api/v3/assignee"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithAnonymousUser
    void post_whenUnauthenticated_returns401() throws Exception {
        mockMvc.perform(post("/api/v3/assignee")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validAssignee())))
                .andExpect(status().isUnauthorized());
    }

    // --- 404 Not Found checks (ResponseStatusException -> AdviceController) ---

    @Test
    @WithMockUser
    void getAssignee_whenNotFound_returns404WithBody() throws Exception {
        when(service.getAssignee(999L))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Assignee 999 not found"));

        mockMvc.perform(get("/api/v3/assignee/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Assignee 999 not found"));
    }

    @Test
    @WithMockUser
    void delete_whenNotFound_returns404WithBody() throws Exception {
        doThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Assignee 999 not found"))
                .when(service).deleteAssignee(999L);

        mockMvc.perform(delete("/api/v3/assignee/999")
                        .with(csrf()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Assignee 999 not found"));
    }

    // --- 400 Bad Request checks (validation / bad input / service Exception) ---

    @Test
    @WithMockUser
    void getAssignee_withInvalidId_returns400WithBody() throws Exception {
        mockMvc.perform(get("/api/v3/assignee/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @WithMockUser
    void post_whenSizeConstraintFails_returns400WithBody() throws Exception {
        Assignee invalid = Assignee.builder()
                .name("")
                .email("robert@example.com")
                .build();

        mockMvc.perform(post("/api/v3/assignee")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @WithMockUser
    void put_whenServiceThrowsException_returns400WithBody() throws Exception {
        when(service.updateAssignee(eq(1L), any(Assignee.class)))
                .thenThrow(new IllegalArgumentException("Invalid assignee update"));

        mockMvc.perform(put("/api/v3/assignee/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validAssignee())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Invalid assignee update"));
    }
}