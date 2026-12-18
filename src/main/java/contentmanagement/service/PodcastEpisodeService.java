package contentmanagement.service;

import contentmanagement.dto.PodcastEpisodeRequest;
import contentmanagement.dto.PodcastEpisodeResponse;
import contentmanagement.entity.Podcast;
import contentmanagement.entity.PodcastEpisode;
import contentmanagement.exception.DuplicateResourceException;
import contentmanagement.exception.ResourceNotFoundException;
import contentmanagement.mapper.PodcastEpisodeMapper;
import contentmanagement.repository.PodcastEpisodeRepository;
import contentmanagement.repository.PodcastRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PodcastEpisodeService {

    private final PodcastRepository podcastRepository;
    private final PodcastEpisodeRepository episodeRepository;

    @Transactional
    public PodcastEpisodeResponse create(Long podcastId, PodcastEpisodeRequest request) {
        Podcast podcast = podcastRepository.findById(podcastId)
                .orElseThrow(() -> new ResourceNotFoundException("Podcast", podcastId));
        checkNumberIsFree(podcastId, request.episodeNumber());

        PodcastEpisode episode = PodcastEpisodeMapper.toEntity(request);
        episode.setPodcast(podcast);
        return PodcastEpisodeMapper.toResponse(episodeRepository.save(episode));
    }

    @Transactional(readOnly = true)
    public List<PodcastEpisodeResponse> findAll(Long podcastId) {
        ensurePodcastExists(podcastId);
        return episodeRepository.findByPodcastIdOrderByEpisodeNumber(podcastId).stream()
                .map(PodcastEpisodeMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public PodcastEpisodeResponse findById(Long podcastId, Long episodeId) {
        return PodcastEpisodeMapper.toResponse(getEpisodeOrThrow(podcastId, episodeId));
    }

    @Transactional
    public PodcastEpisodeResponse update(Long podcastId, Long episodeId, PodcastEpisodeRequest request) {
        PodcastEpisode episode = getEpisodeOrThrow(podcastId, episodeId);
        if (!episode.getEpisodeNumber().equals(request.episodeNumber())) {
            checkNumberIsFree(podcastId, request.episodeNumber());
        }
        PodcastEpisodeMapper.updateEntity(episode, request);
        return PodcastEpisodeMapper.toResponse(episode);
    }

    @Transactional
    public void delete(Long podcastId, Long episodeId) {
        episodeRepository.delete(getEpisodeOrThrow(podcastId, episodeId));
    }

    private void ensurePodcastExists(Long podcastId) {
        if (!podcastRepository.existsById(podcastId)) {
            throw new ResourceNotFoundException("Podcast", podcastId);
        }
    }

    private PodcastEpisode getEpisodeOrThrow(Long podcastId, Long episodeId) {
        return episodeRepository.findByIdAndPodcastId(episodeId, podcastId)
                .orElseThrow(() -> new ResourceNotFoundException("Podcast episode", episodeId));
    }

    private void checkNumberIsFree(Long podcastId, Integer episodeNumber) {
        if (episodeRepository.existsByPodcastIdAndEpisodeNumber(podcastId, episodeNumber)) {
            throw new DuplicateResourceException(
                    "Episode number " + episodeNumber + " already exists in podcast " + podcastId);
        }
    }
}