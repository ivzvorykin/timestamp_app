package example.org.service;

import example.org.entity.TimestampEntity;
import example.org.repository.TimestampRepository;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Slf4j
@Service
public class TimestampStorageService {
    private Thread storageThread;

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

    // method for tests
    public void store() throws InterruptedException {
        storeNextTimestamp();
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
            putIntoQueueAndPause(timestamp);
            return;
        }

        try {
            saveTimestamp(timestamp);
            availabilityService.markAsSuccess();
        } catch (DataAccessException e) {
            availabilityService.markAsFail();
            putIntoQueueAndPause(timestamp);
        }
    }

    private void saveTimestamp(LocalDateTime timestamp) {
        TimestampEntity entity = TimestampEntity.builder()
                .createdAt(timestamp)
                .build();
        repository.save(entity);
        log.info("Saved timestamp: {}", timestamp);
    }

    private void putIntoQueueAndPause(LocalDateTime timestamp) throws InterruptedException {
        queue.put(timestamp);
        Thread.sleep(100);
    }
}
