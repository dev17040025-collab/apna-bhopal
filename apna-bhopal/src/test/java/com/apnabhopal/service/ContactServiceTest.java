package com.apnabhopal.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

import com.apnabhopal.dto.ContactRequest;
import com.apnabhopal.entity.ContactMessage;
import com.apnabhopal.exception.ApiException;
import com.apnabhopal.exception.ResourceNotFoundException;
import com.apnabhopal.repository.ContactMessageRepository;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

/**
 * Unit tests for contact-message creation, input validation, and deletion.
 *
 * <p>The repository mock keeps these tests independent of database setup. Its stubs model the
 * persistence outcomes the service needs, while verification checks that invalid messages are
 * not stored and that deletion occurs only for an existing message.
 */
@ExtendWith(MockitoExtension.class)
class ContactServiceTest {

    /** Mocked persistence boundary for contact messages. */
    @Mock
    private ContactMessageRepository repository;

    /** Service under test, with its repository dependency injected by Mockito. */
    @InjectMocks
    private ContactService service;

    /**
     * Covers successful submission of a contact message.
     *
     * <p>Arrange: make save return the input entity with simulated database ID and creation time.
     * Act: submit name, email, and message with surrounding spaces. Assert: the returned DTO
     * contains trimmed values and the repository was called, demonstrating normalization before
     * the saved entity is mapped back to a response.
     */
    @Test
    void createTrimsAcceptedFieldsBeforeSaving() {
        given(repository.save(any(ContactMessage.class))).willAnswer(invocation -> {
            ContactMessage saved = invocation.getArgument(0);
            saved.setId(12L);
            saved.setCreatedAt(LocalDateTime.of(2026, 1, 1, 10, 0));
            return saved;
        });

        var response = service.create(new ContactRequest("  Ravi  ", "  ravi@example.com  ", "  Help me  "));

        assertEquals("Ravi", response.name());
        assertEquals("ravi@example.com", response.email());
        assertEquals("Help me", response.message());
        verify(repository).save(any(ContactMessage.class));
    }

    /**
     * Covers validation of the submitted email address.
     *
     * <p>Act: submit a malformed email with otherwise valid-looking contact details. Assert: the
     * service raises HTTP 400 and Mockito verifies save was never called, ensuring invalid input
     * cannot become a stored contact message.
     */
    @Test
    void invalidEmailIsRejectedBeforePersistence() {
        ApiException error = assertThrows(ApiException.class,
                () -> service.create(new ContactRequest("Ravi", "not-an-email", "Need help")));

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatus());
        verify(repository, org.mockito.Mockito.never()).save(any(ContactMessage.class));
    }

    /**
     * Covers deletion when the requested message ID does not exist.
     *
     * <p>Arrange: stub the existence check to return false. Act: request deletion. Assert: the
     * service raises a not-found exception instead of treating a missing record as a successful
     * deletion.
     */
    @Test
    void deleteRequiresExistingMessage() {
        given(repository.existsById(44L)).willReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> service.delete(44L));
    }

    /**
     * Covers deletion of an existing message.
     *
     * <p>Arrange: report that ID 44 exists. Act: call delete. Assert: the repository receives
     * {@code deleteById(44L)}, confirming the service proceeds only after the existence check.
     */
    @Test
    void deleteRemovesExistingMessage() {
        given(repository.existsById(44L)).willReturn(true);

        service.delete(44L);

        verify(repository).deleteById(44L);
    }
}
