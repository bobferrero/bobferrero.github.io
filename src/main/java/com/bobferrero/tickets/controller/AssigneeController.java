package com.bobferrero.tickets.controller;

import com.bobferrero.tickets.model.Assignee;
import com.bobferrero.tickets.service.AssigneeService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@AllArgsConstructor
@RequestMapping("/api/v3/assignee")
@RestController
public class AssigneeController {

    private final AssigneeService service;

    @GetMapping
    public List<Assignee> getAssignees() {
        return service.getAssignees();
    }

    @GetMapping("{id}")
    public Assignee getAssignee(@PathVariable Long id) {
        return service.getAssignee(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Assignee post(@Valid @RequestBody Assignee assignee) {
        return service.createAssignee(assignee);
    }

    @PutMapping("{id}")
    public Assignee put(@PathVariable Long id, @Valid @RequestBody Assignee assignee) {
        return service.updateAssignee(id, assignee);
    }

    @DeleteMapping("{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.deleteAssignee(id);
    }
}
