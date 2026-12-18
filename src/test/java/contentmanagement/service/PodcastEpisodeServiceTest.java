package contentmanagement.service;

import contentmanagement.dto.PodcastEpisodeRequest;
import contentmanagement.dto.PodcastEpisodeResponse;
import contentmanagement.entity.Podcast;
import contentmanagement.entity.PodcastEpisode;
import contentmanagement.exception.DuplicateResourceException;
import contentmanagement.exception.ResourceNotFoundException;
import contentmanagement.repository.PodcastEpisodeRepository;
import contentmanagement.repository.PodcastRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PodcastEpisodeServiceTest {

    private static final PodcastEpisodeRequest REQUEST =
            new PodcastEpisodeRequest(2, "Episode", "https://example.com/ep.mp3", 600);

    @Mock
    private PodcastRepository podcastRepository;

    @Mock
    private PodcastEpisodeRepository episodeRepository;

    @InjectMocks
    private PodcastEpisodeService episodeService;

    @Test
    void create_whenNumberIsFree_savesEpisodeLinkedToPodcast() {
        Podcast podcast = podcast(1L);
        when(podcastRepository.findById(1L)).thenReturn(Optional.of(podcast));
        when(episodeRepository.existsByPodcastIdAndEpisodeNumber(1L, 2)).thenReturn(false);
        when(episodeRepository.save(any(PodcastEpisode.class))).thenAnswer(invocation -> {
            PodcastEpisode episode = invocation.getArgument(0);
            episode.setId(10L);
            return episode;
        });

        PodcastEpisodeResponse response = episodeService.create(1L, REQUEST);

        assertThat(response.id()).isEqualTo(10L);
        assertThat(response.episodeNumber()).isEqualTo(2);
        ArgumentCaptor<PodcastEpisode> captor = ArgumentCaptor.forClass(PodcastEpisode.class);
        verify(episodeRepository).save(captor.capture());
        assertThat(captor.getValue().getPodcast()).isSameAs(podcast);
    }

    @Test
    void create_whenNumberIsTaken_throwsDuplicateAndDoesNotSave() {
        when(podcastRepository.findById(1L)).thenReturn(Optional.of(podcast(1L)));
        when(episodeRepository.existsByPodcastIdAndEpisodeNumber(1L, 2)).thenReturn(true);

        assertThatThrownBy(() -> episodeService.create(1L, REQUEST))
                .isInstanceOf(DuplicateResourceException.class);
        verify(episodeRepository, never()).save(any());
    }

    @Test
    void create_whenPodcastMissing_throwsNotFound() {
        when(podcastRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> episodeService.create(99L, REQUEST))
                .isInstanceOf(ResourceNotFoundException.class);
        verifyNoInteractions(episodeRepository);
    }

    @Test
    void update_toNumberUsedByAnotherEpisode_throwsDuplicate() {
        PodcastEpisode existing = episode(10L, podcast(1L), 1);
        when(episodeRepository.findByIdAndPodcastId(10L, 1L)).thenReturn(Optional.of(existing));
        when(episodeRepository.existsByPodcastIdAndEpisodeNumber(1L, 2)).thenReturn(true);

        assertThatThrownBy(() -> episodeService.update(1L, 10L, REQUEST))
                .isInstanceOf(DuplicateResourceException.class);
    }

    @Test
    void update_keepingSameNumber_skipsDuplicateCheckAndChangesFields() {
        PodcastEpisode existing = episode(10L, podcast(1L), 2);
        when(episodeRepository.findByIdAndPodcastId(10L, 1L)).thenReturn(Optional.of(existing));

        PodcastEpisodeResponse response = episodeService.update(1L, 10L, REQUEST);

        assertThat(response.title()).isEqualTo("Episode");
        assertThat(existing.getDurationSeconds()).isEqualTo(600);
        verify(episodeRepository, never()).existsByPodcastIdAndEpisodeNumber(any(), any());
    }

    @Test
    void delete_whenEpisodeNotInThisPodcast_throwsNotFoundAndDeletesNothing() {
        when(episodeRepository.findByIdAndPodcastId(10L, 1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> episodeService.delete(1L, 10L))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(episodeRepository, never()).delete(any());
    }

    private Podcast podcast(Long id) {
        Podcast podcast = new Podcast();
        podcast.setId(id);
        podcast.setTitle("Podcast");
        return podcast;
    }

    private PodcastEpisode episode(Long id, Podcast podcast, int number) {
        PodcastEpisode episode = new PodcastEpisode();
        episode.setId(id);
        episode.setPodcast(podcast);
        episode.setEpisodeNumber(number);
        episode.setTitle("Old title");
        episode.setAudioUrl("https://example.com/old.mp3");
        episode.setDurationSeconds(100);
        return episode;
    }
}