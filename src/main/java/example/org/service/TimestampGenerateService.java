package example.org.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Slf4j
@Service
public class TimestampGenerateService {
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
