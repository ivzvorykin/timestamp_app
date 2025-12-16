package example.org.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

@Slf4j
@Component
public final class TimestampQueue {
    private final BlockingQueue<LocalDateTime> queue = new LinkedBlockingQueue<>(15000);

    public void put(LocalDateTime timestamp) {
        boolean isOffered = queue.offer(timestamp);
        if (!isOffered) {
            log.warn("Queue is full. Dropping value: {}", timestamp);
        }
    }

    public LocalDateTime take() throws InterruptedException {
        return queue.take();
    }
}
