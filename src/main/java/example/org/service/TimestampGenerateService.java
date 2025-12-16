package example.org.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;


@Service
public class TimestampGenerateService {
    private static final Logger log = LoggerFactory.getLogger(TimestampGenerateService.class);
    private final TimestampQueue queue;

    public TimestampGenerateService(TimestampQueue queue) {
        this.queue = queue;
    }

    @Scheduled(fixedRate = 1000)
    public void generateTimestamp() {
        LocalDateTime now = LocalDateTime.now();
        queue.put(now);
        log.debug("Generated timestamp: {}", now);
    }
}
