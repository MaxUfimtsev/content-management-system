package contentmanagement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record PodcastEpisodeRequest(
        @NotNull @Positive Integer episodeNumber,
        @NotBlank @Size(max = 255) String title,
        @NotBlank @Size(max = 500) String audioUrl,
        @NotNull @Positive Integer durationSeconds
) {
}