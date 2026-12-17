package com.eventflow.service.implementations;

import com.eventflow.entity.Event;
import com.eventflow.enums.RegistrationStatus;
import com.eventflow.repository.RegistrationRepository;
import org.springframework.stereotype.Component;

/** Moves the longest-waiting registrations into free seats. Call inside a transaction holding the event lock. */
@Component
public class WaitlistPromoter {
    private final RegistrationRepository registrations;

    public WaitlistPromoter(RegistrationRepository registrations) {
        this.registrations = registrations;
    }

    public void promote(Event event) {
        if (!event.getStatus().acceptsRegistrations()) return;
        long free = event.getRegistrationLimit()
                - registrations.countByEventIdAndStatus(event.getId(), RegistrationStatus.CONFIRMED);
        while (free > 0) {
            var next = registrations.findFirstByEventIdAndStatusOrderByRegisteredAtAscIdAsc(
                    event.getId(), RegistrationStatus.WAITLISTED);
            if (next.isEmpty()) return;
            next.get().setStatus(RegistrationStatus.CONFIRMED);
            registrations.saveAndFlush(next.get());
            free--;
        }
    }
}
