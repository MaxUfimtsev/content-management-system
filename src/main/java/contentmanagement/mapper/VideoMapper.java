package contentmanagement.mapper;

import contentmanagement.dto.VideoRequest;
import contentmanagement.dto.VideoResponse;
import contentmanagement.entity.Video;

public final class VideoMapper {

    private VideoMapper() {
    }

    public static Video toEntity(VideoRequest request) {
        Video video = new Video();
        updateEntity(video, request);
        return video;
    }

    public static void updateEntity(Video video, VideoRequest request) {
        video.setTitle(request.title());
        video.setUrl(request.url());
        video.setDurationSeconds(request.durationSeconds());
    }

    public static VideoResponse toResponse(Video video) {
        return new VideoResponse(
                video.getId(),
                video.getTitle(),
                video.getUrl(),
                video.getDurationSeconds()
        );
    }
}