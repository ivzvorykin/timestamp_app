import example.org.repository.TimestampRepository;
import example.org.service.DbAvailabilityService;
import example.org.service.TimestampQueue;
import example.org.service.TimestampStorageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ActiveProfiles("test")
@ExtendWith(MockitoExtension.class)
public class TimestampStorageServiceTest {
    @Mock
    TimestampQueue queue;

    @Mock
    TimestampRepository repository;

    @Mock
    DbAvailabilityService dbAvailabilityService;

    @Mock
    TimestampStorageService timestampStorageService;

    @BeforeEach
    public void setUp() {
        timestampStorageService = new TimestampStorageService(queue, repository, dbAvailabilityService);
    }

    @Test
    @DisplayName("Timestamp saved when DB is available")
    public void shouldSaveTimestampInDbWhenAvailable() throws InterruptedException {
        LocalDateTime timestamp = LocalDateTime.of(2025, 12, 17, 0, 0, 0);

        when(queue.take()).thenReturn(timestamp);
        when(dbAvailabilityService.isWritable()).thenReturn(true);

        timestampStorageService.store();
        verify(repository).save(any());
    }

    @Test
    @DisplayName("Timestamp is not saved when DB is unavailable, return in queue")
    public void shouldNotSaveTimestampInDbAndShouldReturnIntoQueue() throws InterruptedException {
        LocalDateTime timestamp = LocalDateTime.of(2025, 12, 17, 0, 0, 0);

        when(queue.take()).thenReturn(timestamp);
        when(dbAvailabilityService.isWritable()).thenReturn(false);

        timestampStorageService.store();
        verify(repository, never()).save(any());
        verify(queue).put(timestamp);
    }

    @Test
    @DisplayName("Timestamp is not saved when DB throws exception, return in queue")
    public void shouldNotSaveTimestampInDbAndShouldReturnIntoQueueWhenExceptionThrown() throws InterruptedException {
        LocalDateTime timestamp = LocalDateTime.of(2025, 12, 17, 0, 0, 0);

        when(queue.take()).thenReturn(timestamp);
        when(dbAvailabilityService.isWritable()).thenReturn(true);
        doThrow(new DataAccessResourceFailureException("Oh no, something wrong with our test DB..."))
                .when(repository).save(any());

        timestampStorageService.store();
        verify(queue).put(timestamp);
        verify(dbAvailabilityService).markAsFail();
    }
}
