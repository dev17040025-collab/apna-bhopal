package com.apnabhopal.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/**
 * Unit tests for converting display text into URL-safe slugs.
 *
 * <p>{@code SlugUtil} is a pure utility with no collaborators, so these tests use plain JUnit.
 * The examples cover normalization, fallback behavior, and the maximum output length expected
 * by callers that persist slugs as URL identifiers.
 */
class SlugUtilTest {

    /**
     * Covers transliteration and separator normalization.
     *
     * <p>Act: convert text containing an accented character, whitespace, punctuation, and an
     * ampersand. Assert: accents are reduced to their base letter and runs of non-alphanumeric
     * characters collapse into a single hyphen between words.
     */
    @Test
    void removesDiacriticsAndCollapsesPunctuationIntoHyphens() {
        assertEquals("cafe-bhopal", SlugUtil.toSlug("Café & Bhopal!"));
    }

    /**
     * Covers input for which no usable slug characters can be produced.
     *
     * <p>Both {@code null} and non-ASCII-only text should resolve to the same stable fallback,
     * keeping callers from persisting an empty slug or needing to special-case missing output.
     */
    @Test
    void usesFallbackForNullOrNonAsciiOnlyInput() {
        assertEquals("business", SlugUtil.toSlug(null));
        assertEquals("business", SlugUtil.toSlug("東京"));
    }

    /**
     * Covers the upper length bound and separator cleanup after truncation.
     *
     * <p>The input places a word boundary near the 100-character limit. Assert both the final
     * length and last character so the test catches output that is overlong or ends in a dangling
     * hyphen instead of retaining the final letter.
     */
    @Test
    void limitsSlugToOneHundredCharactersWithoutTrailingHyphen() {
        String slug = SlugUtil.toSlug("a".repeat(98) + " b");

        assertEquals(100, slug.length());
        assertEquals('b', slug.charAt(99));
    }
}
