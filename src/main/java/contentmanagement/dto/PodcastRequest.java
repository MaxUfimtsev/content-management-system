package contentmanagement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PodcastRequest(
        @NotBlank @Size(max = 255) String title
) {
}