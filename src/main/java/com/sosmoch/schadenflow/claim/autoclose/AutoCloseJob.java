package com.sosmoch.schadenflow.claim.autoclose;


import com.sosmoch.schadenflow.claim.ClaimStatus;
import com.sosmoch.schadenflow.claim.domain.ClaimRepository;
import com.sosmoch.schadenflow.claim.exceptions.InvalidClaimTransitionException;
import com.sosmoch.schadenflow.claim.lifecycle.ClaimCommandService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Component
class AutoCloseJob {
    private final ClaimRepository claims;
    private final ClaimCommandService commands;
    private final BusinessDayCalculator calendar;
    private final int afterBusinessDays;
    private final int maxPerRun;

    AutoCloseJob(ClaimRepository claims, ClaimCommandService commands,
                 BusinessDayCalculator calendar, @Value("${claims.auto-close.after-business-days:7}") int afterBusinessDays,
                 @Value("${claims.auto-close.max-per-run:500}") int maxPerRun) {
        this.claims = claims;
        this.commands = commands;
        this.calendar = calendar;
        this.afterBusinessDays = afterBusinessDays;
        this.maxPerRun = maxPerRun;
    }

    @Scheduled(cron = "${claims.auto-close.cron:0 0 2 * * *}")
    void run(){
        LocalDate cutoffDate = calendar.minusBusinessDays(LocalDate.now(), afterBusinessDays);
        LocalDateTime cutoff = cutoffDate.plusDays(1).atStartOfDay();
        log.info("Auto-close: claims resolved on or before {} ({} business days)",
                cutoffDate, afterBusinessDays);

        List<UUID> due = claims.findIdsResolvedBefore(ClaimStatus.RESOLVED, cutoff,
                PageRequest.of(0, maxPerRun));
        String note = "Closed automatically after %d business days without client confirmation".formatted(afterBusinessDays);

        int closed = 0;
        for (UUID claimId : due) {
            try{
                commands.autoClose(claimId, note);
                closed++;
            } catch (InvalidClaimTransitionException e){
                log.debug("Claim {} changed state meanwhile, skipping", claimId);
            } catch (RuntimeException e){
                log.warn("Auto-close failed for claim {}", claimId, e);
            }
        }
        log.info("Auto-close finished: {} closed, {} due", closed, due.size());
    }
}
