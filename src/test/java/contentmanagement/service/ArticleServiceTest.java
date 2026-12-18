package contentmanagement.service;

import contentmanagement.dto.ArticleRequest;
import contentmanagement.dto.ArticleResponse;
import contentmanagement.entity.Article;
import contentmanagement.exception.ResourceNotFoundException;
import contentmanagement.repository.ArticleRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ArticleServiceTest {

    @Mock
    private ArticleRepository articleRepository;

    @InjectMocks
    private ArticleService articleService;

    @Test
    void create_savesArticleAndReturnsResponseWithId() {
        ArticleRequest request = new ArticleRequest("Title", "Text", "Author", LocalDate.of(2026, 12, 17));
        when(articleRepository.save(any(Article.class))).thenAnswer(invocation -> {
            Article article = invocation.getArgument(0);
            article.setId(1L);
            return article;
        });

        ArticleResponse response = articleService.create(request);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.title()).isEqualTo("Title");
        assertThat(response.publishedAt()).isEqualTo(LocalDate.of(2026, 12, 17));
        verify(articleRepository).save(any(Article.class));
    }

    @Test
    void findAll_returnsAllArticles() {
        when(articleRepository.findAll()).thenReturn(List.of(article(1L), article(2L)));

        List<ArticleResponse> result = articleService.findAll();

        assertThat(result).hasSize(2);
    }

    @Test
    void findById_whenArticleExists_returnsIt() {
        when(articleRepository.findById(1L)).thenReturn(Optional.of(article(1L)));

        ArticleResponse response = articleService.findById(1L);

        assertThat(response.id()).isEqualTo(1L);
    }

    @Test
    void findById_whenArticleMissing_throwsNotFound() {
        when(articleRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> articleService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void update_changesFieldsOfExistingArticle() {
        Article existing = article(1L);
        when(articleRepository.findById(1L)).thenReturn(Optional.of(existing));
        ArticleRequest request = new ArticleRequest("New title", "New text", "New author", LocalDate.of(2027, 1, 1));

        ArticleResponse response = articleService.update(1L, request);

        assertThat(response.title()).isEqualTo("New title");
        assertThat(existing.getAuthor()).isEqualTo("New author");
    }

    @Test
    void delete_whenArticleExists_deletesIt() {
        when(articleRepository.existsById(1L)).thenReturn(true);

        articleService.delete(1L);

        verify(articleRepository).deleteById(1L);
    }

    @Test
    void delete_whenArticleMissing_throwsNotFoundAndDeletesNothing() {
        when(articleRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> articleService.delete(99L))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(articleRepository, never()).deleteById(any());
    }

    private Article article(Long id) {
        Article article = new Article();
        article.setId(id);
        article.setTitle("Title");
        article.setText("Text");
        article.setAuthor("Author");
        article.setPublishedAt(LocalDate.of(2026, 12, 17));
        return article;
    }
}