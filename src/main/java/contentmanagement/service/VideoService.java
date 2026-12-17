package contentmanagement.service;

import contentmanagement.dto.VideoRequest;
import contentmanagement.dto.VideoResponse;
import contentmanagement.entity.Video;
import contentmanagement.exception.ResourceNotFoundException;
import contentmanagement.mapper.VideoMapper;
import contentmanagement.repository.VideoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class VideoService {

    private final VideoRepository videoRepository;

    @Transactional
    public VideoResponse create(VideoRequest request) {
        Video saved = videoRepository.save(VideoMapper.toEntity(request));
        return VideoMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<VideoResponse> findAll() {
        return videoRepository.findAll().stream()
                .map(VideoMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public VideoResponse findById(Long id) {
        return VideoMapper.toResponse(getOrThrow(id));
    }

    @Transactional
    public VideoResponse update(Long id, VideoRequest request) {
        Video video = getOrThrow(id);
        VideoMapper.updateEntity(video, request);
        return VideoMapper.toResponse(video);
    }

    @Transactional
    public void delete(Long id) {
        if (!videoRepository.existsById(id)) {
            throw new ResourceNotFoundException("Video", id);
        }
        videoRepository.deleteById(id);
    }

    private Video getOrThrow(Long id) {
        return videoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Video", id));
    }
}