package com.bobferrero.tickets.dao;

import com.bobferrero.tickets.model.Assignee;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AssigneeRepository
        extends JpaRepository<Assignee, Long> {

}