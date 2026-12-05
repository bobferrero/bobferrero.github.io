package com.bobferrero.tickets.service;

import com.bobferrero.tickets.dao.StatusRepository;
import com.bobferrero.tickets.model.Status;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class StatusService {

    private final StatusRepository repository;

    public StatusService(StatusRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Status> getStatuses() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Status getStatus(Long id) {
        return repository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND,
                                "Status not found: " + id
                        )
                );
    }

    public Status createStatus(Status status) {
        status.setId(null);
        return repository.save(status);
    }

    public Status updateStatus(Long id, Status updatedStatus) {

        Status existing = getStatus(id);

        existing.setCode(updatedStatus.getCode());
        existing.setDescription(updatedStatus.getDescription());

        return repository.save(existing);
    }

    public boolean deleteStatus(Long id) {

        if (!repository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Status not found: " + id
            );
        }

        repository.deleteById(id);

        return true;
    }
}
