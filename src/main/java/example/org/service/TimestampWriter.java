package example.org.service;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class TimestampWriter {

    private static final Logger log =
            LoggerFactory.getLogger(TimestampWriter.class);

    private final TimestampQueue queue;

    public TimestampWriter(TimestampQueue queue) {
        this.queue = queue;
    }

    @PostConstruct
    public void start() {
        Thread worker = new Thread(() -> this.run());
        worker.setDaemon(true);
        worker.start();
    }

    private void run() {
        while (true) {
            try {
                LocalDateTime timestamp = queue.take();
                log.info("Taken timestamp: {}", timestamp);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }
}
