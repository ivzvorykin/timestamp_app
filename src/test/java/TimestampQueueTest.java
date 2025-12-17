import example.org.service.TimestampQueue;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

public class TimestampQueueTest {
    private TimestampQueue queue;

    @BeforeEach
    public void setUp() {
        queue = new TimestampQueue();
    }

    @Test
    @DisplayName("Insert order test")
    public void shouldReturnValuesInInsertOrder() throws InterruptedException {
        LocalDateTime first = LocalDateTime.of(2025, 12, 17, 0, 0, 0);
        LocalDateTime second = LocalDateTime.of(2025, 12, 17, 0, 0, 1);

        queue.put(first);
        queue.put(second);

        assertThat(queue.take().isEqual(first));
        assertThat(queue.take().isEqual(second));
    }

    @Test
    @DisplayName("Queue drop the element when overflowed")
    public void shouldDropElementWhenOverflowed() throws InterruptedException {
        int queueCapacity = 15000;
        LocalDateTime outOfQueue = LocalDateTime.of(2025, 12, 18, 0, 0, 1);

        for (int i = 0; i < queueCapacity; i++) {
            LocalDateTime inQueue = LocalDateTime.of(2025, 12, 17, 0, 0, i % 60);
            queue.put(inQueue);
        }
        queue.put(outOfQueue);
        for (int i = 0; i < queueCapacity; i++) {
            LocalDateTime value = queue.take();
            assertThat(value).isNotEqualTo(outOfQueue);
        }
    }
}
