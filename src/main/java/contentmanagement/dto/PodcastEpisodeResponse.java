package contentmanagement.dto;

public record PodcastEpisodeResponse(
        Long id,
        Integer episodeNumber,
        String title,
        String audioUrl,
        Integer durationSeconds
) {
}