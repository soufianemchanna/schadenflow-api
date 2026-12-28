package com.sosmoch.schadenflow.core.events;


import org.springframework.modulith.events.IncompleteEventPublications;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
class IncompleteEventsRetry {
    private final IncompleteEventPublications publications;

    IncompleteEventsRetry(IncompleteEventPublications publications) { this.publications = publications; }

    @Scheduled(initialDelayString = "PT1M", fixedDelayString = "PT5M")
    void retry() {
        publications.resubmitIncompletePublicationsOlderThan(Duration.ofMinutes(2));
    }
}
