import example.org.service.TimestampGenerateService;
import example.org.service.TimestampQueue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class TimestampGenerateServiceTest {
    @Mock
    TimestampQueue queue;

    TimestampGenerateService service;

    @BeforeEach
    public void setUp() {
        service = new TimestampGenerateService(queue);
    }

    @Test
    @DisplayName("Generator put timestamps in queue")
    public void shouldPutTimestampsInQueue(){
        service.generateTimestamp();
        verify(queue).put(any(LocalDateTime.class));
    }

}
