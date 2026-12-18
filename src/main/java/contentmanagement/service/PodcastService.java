package contentmanagement.service;

import contentmanagement.dto.PodcastRequest;
import contentmanagement.dto.PodcastResponse;
import contentmanagement.entity.Podcast;
import contentmanagement.exception.ResourceNotFoundException;
import contentmanagement.mapper.PodcastMapper;
import contentmanagement.repository.PodcastRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PodcastService {

    private final PodcastRepository podcastRepository;

    @Transactional
    public PodcastResponse create(PodcastRequest request) {
        Podcast saved = podcastRepository.save(PodcastMapper.toEntity(request));
        return PodcastMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<PodcastResponse> findAll() {
        return podcastRepository.findAll().stream()
                .map(PodcastMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public PodcastResponse findById(Long id) {
        return PodcastMapper.toResponse(getOrThrow(id));
    }

    @Transactional
    public PodcastResponse update(Long id, PodcastRequest request) {
        Podcast podcast = getOrThrow(id);
        PodcastMapper.updateEntity(podcast, request);
        return PodcastMapper.toResponse(podcast);
    }

    @Transactional
    public void delete(Long id) {
        podcastRepository.delete(getOrThrow(id));
    }

    private Podcast getOrThrow(Long id) {
        return podcastRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Podcast", id));
    }
}