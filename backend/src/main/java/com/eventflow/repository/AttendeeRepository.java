package com.eventflow.repository;

import com.eventflow.entity.Attendee;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AttendeeRepository extends JpaRepository<Attendee, Long> {
    Optional<Attendee> findByEmailIgnoreCase(String email);

    @Query("""
            select a from Attendee a where lower(a.name) like :pattern escape '!'
            or lower(a.email) like :pattern escape '!' or lower(a.contact) like :pattern escape '!'
            """)
    Page<Attendee> search(@Param("pattern") String pattern, Pageable pageable);
}
