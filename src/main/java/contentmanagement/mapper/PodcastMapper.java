package contentmanagement.mapper;

import contentmanagement.dto.PodcastEpisodeResponse;
import contentmanagement.dto.PodcastRequest;
import contentmanagement.dto.PodcastResponse;
import contentmanagement.entity.Podcast;

import java.util.List;

public final class PodcastMapper {

    private PodcastMapper() {
    }

    public static Podcast toEntity(PodcastRequest request) {
        Podcast podcast = new Podcast();
        updateEntity(podcast, request);
        return podcast;
    }

    public static void updateEntity(Podcast podcast, PodcastRequest request) {
        podcast.setTitle(request.title());
    }

    public static PodcastResponse toResponse(Podcast podcast) {
        List<PodcastEpisodeResponse> episodes = podcast.getEpisodes().stream()
                .map(PodcastEpisodeMapper::toResponse)
                .toList();
        return new PodcastResponse(podcast.getId(), podcast.getTitle(), episodes);
    }
}