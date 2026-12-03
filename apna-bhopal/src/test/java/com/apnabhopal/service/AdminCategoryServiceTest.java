package com.apnabhopal.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

import com.apnabhopal.dto.CategoryRequest;
import com.apnabhopal.entity.Category;
import com.apnabhopal.exception.ApiException;
import com.apnabhopal.repository.CategoryRepository;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

/**
 * Unit tests for the category administration service.
 *
 * <p>These are isolated unit tests: Mockito replaces the repository, so no database or Spring
 * application context is required. Each test follows Arrange-Act-Assert: stub the repository
 * behavior, call the service method, then verify the returned result and important interactions.
 * The scenarios cover input normalization, uniqueness protection, default values, and sorting.
 */
@ExtendWith(MockitoExtension.class)
class AdminCategoryServiceTest {

    /** Mocked persistence boundary; each test defines only the repository behavior it needs. */
    @Mock
    private CategoryRepository categoryRepository;

    /** Mockito creates the service and injects the repository mock into its constructor. */
    @InjectMocks
    private AdminCategoryService service;

    /**
     * Covers the successful category-creation path.
     *
     * <p>Arrange: tell the mock that the generated slug is unused. The save answer returns the
     * same entity after adding an ID, which approximates the value a real repository returns
     * after persistence.
     *
     * <p>Act: create a category with surrounding whitespace, punctuation, an icon, and no active
     * flag. This exercises trimming, slug generation, icon mapping, and the default-active rule.
     *
     * <p>Assert: verify the response contains the cleaned name, stable slug, supplied icon, and
     * active default, and confirm the service called the repository save operation.
     */
    @Test
    void createTrimsNameAndBuildsStableSlug() {
        given(categoryRepository.existsBySlug("tea-coffee")).willReturn(false);
        given(categoryRepository.save(any(Category.class))).willAnswer(invocation -> {
            Category saved = invocation.getArgument(0);
            saved.setId(7L);
            return saved;
        });

        var result = service.create(new CategoryRequest("  Tea & Coffee  ", "☕", null));

        assertEquals("Tea & Coffee", result.name());
        assertEquals("tea-coffee", result.slug());
        assertEquals("☕", result.icon());
        assertTrue(result.active());
        verify(categoryRepository).save(any(Category.class));
    }

    /**
     * Covers the duplicate-slug guard in the create path.
     *
     * <p>Arrange: simulate a category already owning the normalized slug. Act: attempt to create
     * another category that produces that slug. Assert: the service reports HTTP 409 Conflict
     * and never calls save, proving the duplicate is rejected before persistence.
     */
    @Test
    void rejectsDuplicateSlugWithoutSavingAnotherCategory() {
        given(categoryRepository.existsBySlug("tea")).willReturn(true);

        ApiException error = assertThrows(ApiException.class,
                () -> service.create(new CategoryRequest("Tea", null, true)));

        assertEquals(HttpStatus.CONFLICT, error.getStatus());
        verify(categoryRepository, org.mockito.Mockito.never()).save(any(Category.class));
    }

    /**
     * Covers the ordering contract of the category list response.
     *
     * <p>Arrange: return names in deliberately non-alphabetical order and give them different
     * active states. Act: request the service list. Assert: names are sorted case-insensitively
     * regardless of repository order, and the response still carries each category's active state.
     */
    @Test
    void listSortsNamesWithoutDependingOnRepositoryOrder() {
        given(categoryRepository.findAll()).willReturn(List.of(
                category(1L, "Zebra", true),
                category(2L, "apple", false)));

        var results = service.list();

        assertEquals(List.of("apple", "Zebra"), results.stream().map(result -> result.name()).toList());
        assertFalse(results.get(0).active());
    }

    /**
     * Creates a minimal category fixture for list tests.
     *
     * <p>Using this helper keeps fixture construction consistent while leaving each test focused
     * on the service behavior it is demonstrating.
     */
    private static Category category(Long id, String name, boolean active) {
        return Category.builder().id(id).name(name).slug(name.toLowerCase()).active(active).build();
    }
}
