package com.eventflow.repository;

import com.eventflow.entity.Registration;
import com.eventflow.enums.RegistrationStatus;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RegistrationRepository extends JpaRepository<Registration, Long> {

    @EntityGraph(attributePaths = {"event", "attendee"})
    @Query("""
            select r from Registration r
            where (:eventId is null or r.event.id = :eventId)
              and (:attendeeId is null or r.attendee.id = :attendeeId)
              and r.status in :statuses
              and (lower(r.event.title) like :pattern escape '!'
                   or lower(r.attendee.name) like :pattern escape '!'
                   or lower(r.attendee.email) like :pattern escape '!')
            """)
    Page<Registration> search(@Param("eventId") Long eventId, @Param("attendeeId") Long attendeeId,
                              @Param("statuses") Collection<RegistrationStatus> statuses,
                              @Param("pattern") String pattern, Pageable pageable);

    Optional<Registration> findByEventIdAndAttendeeId(Long eventId, Long attendeeId);

    Optional<Registration> findFirstByEventIdAndStatusOrderByRegisteredAtAscIdAsc(Long eventId, RegistrationStatus status);

    long countByEventIdAndStatus(Long eventId, RegistrationStatus status);

    boolean existsByEventIdAndStatusIn(Long eventId, Collection<RegistrationStatus> statuses);

    boolean existsByAttendeeIdAndStatusIn(Long attendeeId, Collection<RegistrationStatus> statuses);

    @Modifying(flushAutomatically = true)
    @Query("delete from Registration r where r.event.id = :eventId")
    void deleteByEventId(@Param("eventId") Long eventId);

    @Modifying(flushAutomatically = true)
    @Query("delete from Registration r where r.attendee.id = :attendeeId")
    void deleteByAttendeeId(@Param("attendeeId") Long attendeeId);

    @Query("""
            select r.event.id as id, count(r) as total from Registration r
            where r.event.id in :ids and r.status = :status group by r.event.id
            """)
    List<IdCount> countByEventIds(@Param("ids") Collection<Long> ids, @Param("status") RegistrationStatus status);

    @Query("""
            select r.attendee.id as id, count(r) as total from Registration r
            where r.attendee.id in :ids and r.status = :status group by r.attendee.id
            """)
    List<IdCount> countByAttendeeIds(@Param("ids") Collection<Long> ids, @Param("status") RegistrationStatus status);

    long countByStatus(RegistrationStatus status);

    @Query("select r.registeredAt from Registration r where r.registeredAt >= :from")
    List<LocalDateTime> findRegistrationDatesSince(@Param("from") LocalDateTime from);

    @Query("""
            select r.event.title as name, count(r) as total from Registration r
            where r.status = :status group by r.event.id, r.event.title order by count(r) desc, r.event.title
            """)
    List<NameCount> topEvents(@Param("status") RegistrationStatus status, Pageable pageable);

    @Query("""
            select v.name as name, count(r) as total from Registration r join r.event e join e.venue v
            where r.status = :status group by v.id, v.name order by count(r) desc, v.name
            """)
    List<NameCount> popularVenues(@Param("status") RegistrationStatus status, Pageable pageable);

    @EntityGraph(attributePaths = {"event", "attendee"})
    List<Registration> findTop5ByOrderByRegisteredAtDescIdDesc();
}
