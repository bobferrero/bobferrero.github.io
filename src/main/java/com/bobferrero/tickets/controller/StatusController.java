package com.bobferrero.tickets.controller;

import com.bobferrero.tickets.model.Status;
import com.bobferrero.tickets.service.StatusService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@AllArgsConstructor
@RequestMapping("/api/v3/status")
@RestController
public class StatusController {

    private final StatusService service;

    @GetMapping
    public List<Status> getStatuses() {
        return service.getStatuses();
    }

    @GetMapping("{id}")
    public Status getStatus(@PathVariable Long id) {
        return service.getStatus(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Status post(@Valid @RequestBody Status status) {
        return service.createStatus(status);
    }

    @PutMapping("{id}")
    public Status put(@PathVariable Long id, @Valid @RequestBody Status status) {
        return service.updateStatus(id, status);
    }

    @DeleteMapping("{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.deleteStatus(id);
    }
}
