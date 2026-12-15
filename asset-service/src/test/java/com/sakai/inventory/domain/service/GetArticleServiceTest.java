package com.sakai.inventory.domain.service;

import com.sakai.inventory.infrastructure.repository.ArticleRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import software.amazon.awssdk.enhanced.dynamodb.document.EnhancedDocument;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Unit-Tests für GetArticleService")
class GetArticleServiceTest {

    @Mock
    private ArticleRepository<EnhancedDocument> articleRepository;

    @InjectMocks
    private GetArticleService getArticleService;

    @Nested
    @DisplayName("Tests für findArticleById")
    class FindArticleByIdTests {

        @Test
        @DisplayName("Sollte ein EnhancedDocument zurückgeben, wenn ein Artikel mit der angegebenen ID gefunden wird")
        void findArticleById_WithValidId_ShouldReturnEnhancedDocument() {
            // Arrange
            String articleId = "article-123-uuid";
            EnhancedDocument expectedDocument = mock(EnhancedDocument.class);
            when(articleRepository.findByIdViaGsi(articleId)).thenReturn(Optional.of(expectedDocument));

            // Act
            Optional<EnhancedDocument> result = getArticleService.findArticleById(articleId);

            // Assert
            assertThat(result)
                    .isPresent()
                    .containsSame(expectedDocument);

            verify(articleRepository).findByIdViaGsi(articleId);
            verifyNoMoreInteractions(articleRepository);
        }

        @Test
        @DisplayName("Sollte Optional.empty zurückgeben, wenn kein Artikel mit der angegebenen ID existiert")
        void findArticleById_WhenArticleNotFound_ShouldReturnEmptyOptional() {
            // Arrange
            String articleId = "non-existent-id";
            when(articleRepository.findByIdViaGsi(articleId)).thenReturn(Optional.empty());

            // Act
            Optional<EnhancedDocument> result = getArticleService.findArticleById(articleId);

            // Assert
            assertThat(result).isEmpty();

            verify(articleRepository).findByIdViaGsi(articleId);
            verifyNoMoreInteractions(articleRepository);
        }

        @Test
        @DisplayName("Sollte Repository bei null als ID aufrufen und das Ergebnis weiterreichen")
        void findArticleById_WithNullId_ShouldDelegateToRepository() {
            // Arrange
            when(articleRepository.findByIdViaGsi(null)).thenReturn(Optional.empty());

            // Act
            Optional<EnhancedDocument> result = getArticleService.findArticleById(null);

            // Assert
            assertThat(result).isEmpty();

            verify(articleRepository).findByIdViaGsi(null);
            verifyNoMoreInteractions(articleRepository);
        }

        @Test
        @DisplayName("Sollte Repository bei leerer ID aufrufen und das Ergebnis weiterreichen")
        void findArticleById_WithEmptyId_ShouldDelegateToRepository() {
            // Arrange
            String emptyId = "";
            when(articleRepository.findByIdViaGsi(emptyId)).thenReturn(Optional.empty());

            // Act
            Optional<EnhancedDocument> result = getArticleService.findArticleById(emptyId);

            // Assert
            assertThat(result).isEmpty();

            verify(articleRepository).findByIdViaGsi(emptyId);
            verifyNoMoreInteractions(articleRepository);
        }

        @Test
        @DisplayName("Sollte Exception propagieren, wenn das Repository einen Fehler wirft")
        void findArticleById_WhenRepositoryThrowsException_ShouldPropagateException() {
            // Arrange
            String articleId = "error-id";
            RuntimeException repositoryException = new RuntimeException("DynamoDB connection failure");
            when(articleRepository.findByIdViaGsi(articleId)).thenThrow(repositoryException);

            // Act & Assert
            assertThatThrownBy(() -> getArticleService.findArticleById(articleId))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessage("DynamoDB connection failure");

            verify(articleRepository).findByIdViaGsi(articleId);
            verifyNoMoreInteractions(articleRepository);
        }
    }
}
