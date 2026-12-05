package com.bobferrero.tickets.service;

import com.bobferrero.tickets.dao.AssigneeRepository;
import com.bobferrero.tickets.model.Assignee;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class AssigneeService {

    private final AssigneeRepository repository;

    public AssigneeService(AssigneeRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Assignee> getAssignees() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Assignee getAssignee(Long id) {
        return repository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND,
                                "Assignee not found: " + id
                        )
                );
    }

    public Assignee createAssignee(Assignee assignee) {
        assignee.setId(null);
        return repository.save(assignee);
    }

    public Assignee updateAssignee(Long id, Assignee updatedAssignee) {

        Assignee existing = getAssignee(id);

        existing.setName(updatedAssignee.getName());
        existing.setEmail(updatedAssignee.getEmail());

        return repository.save(existing);
    }

    public boolean deleteAssignee(Long id) {

        if (!repository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Assignee not found: " + id
            );
        }

        repository.deleteById(id);

        return true;
    }
}
