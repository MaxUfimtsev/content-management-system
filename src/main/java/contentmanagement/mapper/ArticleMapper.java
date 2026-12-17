package contentmanagement.mapper;

import contentmanagement.dto.ArticleRequest;
import contentmanagement.dto.ArticleResponse;
import contentmanagement.entity.Article;

public final class ArticleMapper {

    private ArticleMapper() {
    }

    public static Article toEntity(ArticleRequest request) {
        Article article = new Article();
        updateEntity(article, request);
        return article;
    }

    public static void updateEntity(Article article, ArticleRequest request) {
        article.setTitle(request.title());
        article.setText(request.text());
        article.setAuthor(request.author());
        article.setPublishedAt(request.publishedAt());
    }

    public static ArticleResponse toResponse(Article article) {
        return new ArticleResponse(
                article.getId(),
                article.getTitle(),
                article.getText(),
                article.getAuthor(),
                article.getPublishedAt()
        );
    }
}