package com.eventflow.repository;

import com.eventflow.entity.Event;
import com.eventflow.enums.EventStatus;
import com.eventflow.enums.RegistrationStatus;
import jakarta.persistence.LockModeType;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EventRepository extends JpaRepository<Event, Long>, JpaSpecificationExecutor<Event> {

    @Override
    @EntityGraph(attributePaths = {"organizer", "venue"})
    Page<Event> findAll(Specification<Event> spec, Pageable pageable);

    @Override
    @EntityGraph(attributePaths = {"organizer", "venue"})
    List<Event> findAll(Specification<Event> spec, org.springframework.data.domain.Sort sort);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Event e where e.id = :id")
    Optional<Event> findByIdForUpdate(@Param("id") Long id);

    @Query("""
            select e from Event e join fetch e.organizer join fetch e.venue
            where e.id in (select r.event.id from Registration r where r.attendee.id = :attendeeId and r.status = :status)
            order by e.eventDate
            """)
    List<Event> findByAttendee(@Param("attendeeId") Long attendeeId, @Param("status") RegistrationStatus status);

    @EntityGraph(attributePaths = {"organizer", "venue"})
    List<Event> findTop5ByStatusInAndEventDateAfterOrderByEventDateAsc(Collection<EventStatus> statuses, LocalDateTime after);

    @EntityGraph(attributePaths = {"organizer", "venue"})
    List<Event> findTop5ByOrderByCreatedAtDescIdDesc();

    boolean existsByOrganizerId(Long organizerId);

    boolean existsByVenueId(Long venueId);

    @Query("select coalesce(max(e.registrationLimit), 0) from Event e where e.venue.id = :venueId")
    int maxRegistrationLimitForVenue(@Param("venueId") Long venueId);

    @Query("select e.organizer.id as id, count(e) as total from Event e where e.organizer.id in :ids group by e.organizer.id")
    List<IdCount> countByOrganizerIds(@Param("ids") Collection<Long> ids);

    @Query("select e.venue.id as id, count(e) as total from Event e where e.venue.id in :ids group by e.venue.id")
    List<IdCount> countByVenueIds(@Param("ids") Collection<Long> ids);

    @Query("select distinct e.category from Event e order by e.category")
    List<String> findCategories();

    @Query("select e.eventDate from Event e where e.eventDate >= :from and e.eventDate < :to")
    List<LocalDateTime> findEventDatesBetween(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);

    long countByStatus(EventStatus status);
}
