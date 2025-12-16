package example.org.service;

import example.org.entity.TimestampEntity;
import example.org.repository.TimestampRepository;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class TimestampStorageService {
    private Thread storageThread;

    private static final Logger log =
            LoggerFactory.getLogger(TimestampStorageService.class);

    private final TimestampQueue queue;
    private final TimestampRepository repository;
    private final DbAvailabilityService availabilityService;

    public TimestampStorageService(TimestampQueue queue,
                                   TimestampRepository repository,
                                   DbAvailabilityService availabilityService) {
        this.queue = queue;
        this.repository = repository;
        this.availabilityService = availabilityService;
    }

    @PostConstruct
    public void start() {
        storageThread = new Thread(this::run, "timestamp-storage-thread");
        storageThread.start();
        log.info("Timestamp storage service started");
    }

    @PreDestroy
    public void stop() {
        log.info("Timestamp storage service stoped");
        storageThread.interrupt();
    }

    private void run() {
        while (!Thread.currentThread().isInterrupted()) {
            try {
                storeNextTimestamp();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        log.info("Storage thread stoped");
    }

    private void storeNextTimestamp() throws InterruptedException {
        LocalDateTime timestamp = queue.take();

        if (!availabilityService.isWritable()) {
            queue.put(timestamp);
            Thread.sleep(100);
            return;
        }

        try {
            saveTimestamp(timestamp);
            availabilityService.markAsSuccess();
        } catch (DataAccessException e) {
            availabilityService.markAsFail();
            queue.put(timestamp);
            Thread.sleep(100);
        }
    }

    private void saveTimestamp(LocalDateTime timestamp) {
        TimestampEntity entity = TimestampEntity.builder()
                .createdAt(timestamp)
                .build();
        repository.save(entity);
        log.info("Saved timestamp: {}", timestamp);
    }
}
