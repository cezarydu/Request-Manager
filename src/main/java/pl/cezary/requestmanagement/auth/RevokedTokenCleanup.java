package pl.cezary.requestmanagement.auth;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Component
public class RevokedTokenCleanup {

    private final RevokedTokenRepository revokedTokens;

    public RevokedTokenCleanup(RevokedTokenRepository revokedTokens) {
        this.revokedTokens = revokedTokens;
    }

    @Scheduled(cron = "0 0 * * * *")
    @Transactional
    public void purgeExpired() {
        revokedTokens.deleteExpired(Instant.now());
    }
}