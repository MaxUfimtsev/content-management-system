package contentmanagement.service;

import contentmanagement.dto.ArticleRequest;
import contentmanagement.dto.ArticleResponse;
import contentmanagement.entity.Article;
import contentmanagement.exception.ResourceNotFoundException;
import contentmanagement.mapper.ArticleMapper;
import contentmanagement.repository.ArticleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ArticleService {

    private final ArticleRepository articleRepository;

    @Transactional
    public ArticleResponse create(ArticleRequest request) {
        Article saved = articleRepository.save(ArticleMapper.toEntity(request));
        return ArticleMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<ArticleResponse> findAll() {
        return articleRepository.findAll().stream()
                .map(ArticleMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ArticleResponse findById(Long id) {
        return ArticleMapper.toResponse(getOrThrow(id));
    }

    @Transactional
    public ArticleResponse update(Long id, ArticleRequest request) {
        Article article = getOrThrow(id);
        ArticleMapper.updateEntity(article, request);
        return ArticleMapper.toResponse(article);
    }

    @Transactional
    public void delete(Long id) {
        if (!articleRepository.existsById(id)) {
            throw new ResourceNotFoundException("Article", id);
        }
        articleRepository.deleteById(id);
    }

    private Article getOrThrow(Long id) {
        return articleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Article", id));
    }
}