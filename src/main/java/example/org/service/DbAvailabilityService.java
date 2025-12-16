package example.org.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class DbAvailabilityService {
    private volatile long nextTryTime = 0;
    private static final long RETRY_DELAY = 5000L;

    public boolean isWritable() {
        return nextTryTime == 0 || System.currentTimeMillis() >= nextTryTime;
    }

    public void markAsFail() {
        if (nextTryTime == 0) {
            log.warn("DB is unavailable, retry in {} ms", RETRY_DELAY);
            nextTryTime = System.currentTimeMillis() + RETRY_DELAY;
        }
    }

    public void markAsSuccess() {
        if (nextTryTime != 0) {
            log.info("Connection to DB restored");
            nextTryTime = 0;
        }
    }
}
