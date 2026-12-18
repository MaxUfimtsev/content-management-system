package contentmanagement.controller;

import contentmanagement.dto.PodcastRequest;
import contentmanagement.dto.PodcastResponse;
import contentmanagement.service.PodcastService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/podcasts")
@RequiredArgsConstructor
@Tag(name = "Podcasts")
public class PodcastController {

    private final PodcastService podcastService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PodcastResponse create(@Valid @RequestBody PodcastRequest request) {
        return podcastService.create(request);
    }

    @GetMapping
    public List<PodcastResponse> getAll() {
        return podcastService.findAll();
    }

    @GetMapping("/{id}")
    public PodcastResponse getById(@PathVariable Long id) {
        return podcastService.findById(id);
    }

    @PutMapping("/{id}")
    public PodcastResponse update(@PathVariable Long id, @Valid @RequestBody PodcastRequest request) {
        return podcastService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        podcastService.delete(id);
    }
}