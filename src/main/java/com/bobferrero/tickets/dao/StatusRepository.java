package com.bobferrero.tickets.dao;

import com.bobferrero.tickets.model.Status;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StatusRepository
        extends JpaRepository<Status, Long> {

}