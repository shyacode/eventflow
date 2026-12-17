package com.eventflow.repository;

import com.eventflow.entity.Venue;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface VenueRepository extends JpaRepository<Venue, Long> {
    List<Venue> findByLocationContainingIgnoreCaseOrderByName(String location);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select v from Venue v where v.id = :id")
    Optional<Venue> findByIdForUpdate(@Param("id") Long id);

    @Query("""
            select v from Venue v where lower(v.name) like :pattern escape '!'
            or lower(v.location) like :pattern escape '!'
            """)
    Page<Venue> search(@Param("pattern") String pattern, Pageable pageable);
}
