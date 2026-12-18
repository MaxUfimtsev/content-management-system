package contentmanagement.controller;

import contentmanagement.dto.PodcastEpisodeRequest;
import contentmanagement.dto.PodcastEpisodeResponse;
import contentmanagement.service.PodcastEpisodeService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/podcasts/{podcastId}/episodes")
@RequiredArgsConstructor
@Tag(name = "Podcast episodes")
public class PodcastEpisodeController {

    private final PodcastEpisodeService episodeService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PodcastEpisodeResponse create(@PathVariable Long podcastId,
                                         @Valid @RequestBody PodcastEpisodeRequest request) {
        return episodeService.create(podcastId, request);
    }

    @GetMapping
    public List<PodcastEpisodeResponse> getAll(@PathVariable Long podcastId) {
        return episodeService.findAll(podcastId);
    }

    @GetMapping("/{episodeId}")
    public PodcastEpisodeResponse getById(@PathVariable Long podcastId, @PathVariable Long episodeId) {
        return episodeService.findById(podcastId, episodeId);
    }

    @PutMapping("/{episodeId}")
    public PodcastEpisodeResponse update(@PathVariable Long podcastId,
                                         @PathVariable Long episodeId,
                                         @Valid @RequestBody PodcastEpisodeRequest request) {
        return episodeService.update(podcastId, episodeId, request);
    }

    @DeleteMapping("/{episodeId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long podcastId, @PathVariable Long episodeId) {
        episodeService.delete(podcastId, episodeId);
    }
}