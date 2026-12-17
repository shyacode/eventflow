package com.eventflow.repository;

import com.eventflow.entity.Organizer;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OrganizerRepository extends JpaRepository<Organizer, Long> {
    Optional<Organizer> findByEmailIgnoreCase(String email);

    @Query("""
            select o from Organizer o where lower(o.name) like :pattern escape '!'
            or lower(o.email) like :pattern escape '!' or lower(o.organization) like :pattern escape '!'
            """)
    Page<Organizer> search(@Param("pattern") String pattern, Pageable pageable);
}
