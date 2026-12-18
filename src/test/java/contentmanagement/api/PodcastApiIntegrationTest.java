package contentmanagement.api;

import contentmanagement.entity.Podcast;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class PodcastApiIntegrationTest extends AbstractApiTest {

    private static final String EPISODE_1 = """
            {"episodeNumber": 1, "title": "Pilot", "audioUrl": "https://example.com/ep1.mp3", "durationSeconds": 1800}
            """;

    @Test
    void createPodcast_returns201WithEmptyEpisodeList() throws Exception {
        mockMvc.perform(post("/api/podcasts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\": \"My podcast\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("My podcast"))
                .andExpect(jsonPath("$.episodes").isEmpty());
    }

    @Test
    void addEpisode_thenPodcastContainsIt() throws Exception {
        Long podcastId = savePodcast();

        postEpisode(podcastId, EPISODE_1)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.episodeNumber").value(1));

        mockMvc.perform(get("/api/podcasts/{id}", podcastId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.episodes.length()").value(1))
                .andExpect(jsonPath("$.episodes[0].title").value("Pilot"));
    }

    @Test
    void addEpisode_withTakenNumber_returns409() throws Exception {
        Long podcastId = savePodcast();
        postEpisode(podcastId, EPISODE_1).andExpect(status().isCreated());

        postEpisode(podcastId, EPISODE_1).andExpect(status().isConflict());

        assertThat(episodeRepository.count()).isEqualTo(1);
    }

    @Test
    void addEpisode_toMissingPodcast_returns404() throws Exception {
        postEpisode(999L, EPISODE_1).andExpect(status().isNotFound());
    }

    @Test
    void addEpisode_withInvalidDuration_returns400() throws Exception {
        Long podcastId = savePodcast();
        String invalid = """
                {"episodeNumber": 1, "title": "Pilot", "audioUrl": "https://example.com/ep1.mp3", "durationSeconds": 0}
                """;

        postEpisode(podcastId, invalid)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.durationSeconds").exists());
    }

    @Test
    void deletePodcast_alsoRemovesItsEpisodes() throws Exception {
        Long podcastId = savePodcast();
        postEpisode(podcastId, EPISODE_1).andExpect(status().isCreated());

        mockMvc.perform(delete("/api/podcasts/{id}", podcastId))
                .andExpect(status().isNoContent());

        assertThat(podcastRepository.existsById(podcastId)).isFalse();
        assertThat(episodeRepository.count()).isZero();
    }

    private Long savePodcast() {
        Podcast podcast = new Podcast();
        podcast.setTitle("My podcast");
        return podcastRepository.save(podcast).getId();
    }

    private ResultActions postEpisode(Long podcastId, String json) throws Exception {
        return mockMvc.perform(post("/api/podcasts/{id}/episodes", podcastId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json));
    }
}