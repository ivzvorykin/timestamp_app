package example.org.repository;

import example.org.entity.TimestampEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TimestampRepository extends JpaRepository<TimestampEntity, Long> {
}
