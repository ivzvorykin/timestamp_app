package example.org.controller;

import example.org.dto.TimestampDto;
import example.org.repository.TimestampRepository;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/timestamps")
public class TimestampController {
    private final TimestampRepository repository;

    public TimestampController(TimestampRepository repository) {
        this.repository = repository;
    }

    @Validated
    @GetMapping
    public Page<TimestampDto> getTimestamps(
            @RequestParam(defaultValue = "0")
            @Min(0) int page,
            @RequestParam(defaultValue = "10")
            @Min(1)
            @Max(100) int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        return repository.findAll(pageable).map(TimestampDto::fromEntity);
    }
}
