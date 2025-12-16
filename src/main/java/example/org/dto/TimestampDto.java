package example.org.dto;

import example.org.entity.TimestampEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TimestampDto {
    private Long id;
    private LocalDateTime createdAt;

    public static TimestampDto fromEntity(TimestampEntity entity) {
        return TimestampDto.builder()
                .id(entity.getId())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}
