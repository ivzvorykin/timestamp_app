package example.org.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;


@Service
public class TimestampService {
    private static final Logger log = LoggerFactory.getLogger(TimestampService.class);

    @Scheduled(fixedRate = 1000)
    public void generateTimestamp() {
        LocalDateTime now = LocalDateTime.now();
        log.info("Entered timestamp: {}", now);
    }
}
