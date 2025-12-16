package example.org.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;


import java.time.LocalDateTime;

@Entity
@Table(name = "timestamps")
@Getter
@NoArgsConstructor
public class TimestampEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public TimestampEntity(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
