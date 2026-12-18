package contentmanagement.dto;

import java.util.List;

public record PodcastResponse(
        Long id,
        String title,
        List<PodcastEpisodeResponse> episodes
) {
}