package contentmanagement.api;

import contentmanagement.repository.ArticleRepository;
import contentmanagement.repository.PodcastEpisodeRepository;
import contentmanagement.repository.PodcastRepository;
import contentmanagement.repository.VideoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
abstract class AbstractApiTest {

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected ArticleRepository articleRepository;

    @Autowired
    protected VideoRepository videoRepository;

    @Autowired
    protected PodcastRepository podcastRepository;

    @Autowired
    protected PodcastEpisodeRepository episodeRepository;

    @BeforeEach
    void cleanDatabase() {
        episodeRepository.deleteAll();
        podcastRepository.deleteAll();
        articleRepository.deleteAll();
        videoRepository.deleteAll();
    }
}