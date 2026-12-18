package contentmanagement.api;

import contentmanagement.entity.Article;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ArticleApiIntegrationTest extends AbstractApiTest {

    private static final String VALID_ARTICLE = """
            {"title": "Title", "text": "Text", "author": "Author", "publishedAt": "2026-12-17"}
            """;

    @Test
    void createArticle_returns201AndStoresItInDatabase() throws Exception {
        mockMvc.perform(post("/api/articles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_ARTICLE))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.title").value("Title"));

        assertThat(articleRepository.count()).isEqualTo(1);
    }

    @Test
    void createArticle_withBlankTitle_returns400WithFieldError() throws Exception {
        String invalid = """
                {"title": "", "text": "Text", "author": "Author", "publishedAt": "2026-12-17"}
                """;

        mockMvc.perform(post("/api/articles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalid))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.title").exists());

        assertThat(articleRepository.count()).isZero();
    }

    @Test
    void getArticle_returnsStoredArticle() throws Exception {
        Long id = saveArticle();

        mockMvc.perform(get("/api/articles/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.author").value("Author"));
    }

    @Test
    void getArticle_whenMissing_returns404() throws Exception {
        mockMvc.perform(get("/api/articles/{id}", 999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void updateArticle_changesStoredData() throws Exception {
        Long id = saveArticle();
        String updated = """
                {"title": "Updated", "text": "Text", "author": "Author", "publishedAt": "2026-12-18"}
                """;

        mockMvc.perform(put("/api/articles/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updated))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated"));

        assertThat(articleRepository.findById(id).orElseThrow().getTitle()).isEqualTo("Updated");
    }

    @Test
    void deleteArticle_returns204AndRemovesIt() throws Exception {
        Long id = saveArticle();

        mockMvc.perform(delete("/api/articles/{id}", id))
                .andExpect(status().isNoContent());

        assertThat(articleRepository.existsById(id)).isFalse();
    }

    private Long saveArticle() {
        Article article = new Article();
        article.setTitle("Title");
        article.setText("Text");
        article.setAuthor("Author");
        article.setPublishedAt(LocalDate.of(2026, 12, 17));
        return articleRepository.save(article).getId();
    }
}