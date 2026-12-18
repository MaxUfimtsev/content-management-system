package contentmanagement.repository;

import contentmanagement.entity.PodcastEpisode;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PodcastEpisodeRepository extends JpaRepository<PodcastEpisode, Long> {

    List<PodcastEpisode> findByPodcastIdOrderByEpisodeNumber(Long podcastId);

    Optional<PodcastEpisode> findByIdAndPodcastId(Long id, Long podcastId);

    boolean existsByPodcastIdAndEpisodeNumber(Long podcastId, Integer episodeNumber);
}