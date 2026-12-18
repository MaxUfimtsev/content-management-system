package contentmanagement.mapper;

import contentmanagement.dto.PodcastEpisodeRequest;
import contentmanagement.dto.PodcastEpisodeResponse;
import contentmanagement.entity.PodcastEpisode;

public final class PodcastEpisodeMapper {

    private PodcastEpisodeMapper() {
    }

    public static PodcastEpisode toEntity(PodcastEpisodeRequest request) {
        PodcastEpisode episode = new PodcastEpisode();
        updateEntity(episode, request);
        return episode;
    }

    public static void updateEntity(PodcastEpisode episode, PodcastEpisodeRequest request) {
        episode.setEpisodeNumber(request.episodeNumber());
        episode.setTitle(request.title());
        episode.setAudioUrl(request.audioUrl());
        episode.setDurationSeconds(request.durationSeconds());
    }

    public static PodcastEpisodeResponse toResponse(PodcastEpisode episode) {
        return new PodcastEpisodeResponse(
                episode.getId(),
                episode.getEpisodeNumber(),
                episode.getTitle(),
                episode.getAudioUrl(),
                episode.getDurationSeconds()
        );
    }
}