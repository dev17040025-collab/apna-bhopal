package com.apnabhopal.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * Unit tests for mapping application and Spring MVC exceptions to API error responses.
 *
 * <p>The handler is instantiated directly, so these cases do not start a web server or Spring
 * application context. Mockito is used only for framework exception objects whose internals are
 * irrelevant to the mapping. Assertions check both status and response body because together
 * they form the error contract observed by API clients.
 */
class GlobalExceptionHandlerTest {

    /** Direct instance keeps exception-mapping tests independent of controller infrastructure. */
    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    /**
     * Covers the mapping for a missing domain resource.
     *
     * <p>Act: pass a resource-not-found exception with a safe domain message to the handler.
     * Assert: clients receive HTTP 404 and the same message in the standardized error body.
     */
    @Test
    void resourceNotFoundUses404AndPreservesMessage() {
        assertError(handler.notFound(new ResourceNotFoundException("Business nahi mili")),
                HttpStatus.NOT_FOUND, "Business nahi mili");
    }

    /**
     * Covers application exceptions that carry an explicit HTTP status.
     *
     * <p>The test supplies a conflict status and message, then confirms the handler preserves
     * both rather than converting every application error to one generic status.
     */
    @Test
    void apiExceptionUsesItsOwnStatusAndMessage() {
        assertError(handler.api(new ApiException(HttpStatus.CONFLICT, "Duplicate")),
                HttpStatus.CONFLICT, "Duplicate");
    }

    /**
     * Covers both populated and empty bean-validation error collections.
     *
     * <p>Arrange: mock the exception, binding result, and field error so the first call exposes a
     * specific field message. Assert that message is returned with HTTP 400. Then change the
     * stubbed field-error list to empty and call the handler again; the fallback message should
     * be returned. Two calls in this test document how the same exception type handles both
     * detailed and detail-free validation failures.
     */
    @Test
    void validationUsesFirstFieldMessageAndHasFallbackForEmptyErrors() {
        MethodArgumentNotValidException invalid = mock(MethodArgumentNotValidException.class);
        BindingResult bindingResult = mock(BindingResult.class);
        FieldError fieldError = mock(FieldError.class);
        given(invalid.getBindingResult()).willReturn(bindingResult);
        given(bindingResult.getFieldErrors()).willReturn(List.of(fieldError));
        given(fieldError.getDefaultMessage()).willReturn("Name is required");

        assertError(handler.invalid(invalid), HttpStatus.BAD_REQUEST, "Name is required");

        given(bindingResult.getFieldErrors()).willReturn(List.of());
        assertError(handler.invalid(invalid), HttpStatus.BAD_REQUEST, "Galat data bheja gaya");
    }

    /**
     * Covers request-body parsing failures.
     *
     * <p>The low-level exception detail is intentionally not exposed; the API responds with
     * HTTP 400 and a stable, client-readable message for malformed or empty JSON.
     */
    @Test
    void unreadableJsonReturnsStableClientError() {
        assertError(handler.badJson(new Exception()), HttpStatus.BAD_REQUEST, "Galat ya khali data bheja gaya");
    }

    /**
     * Covers the upload-size exception mapping.
     *
     * <p>A mocked framework exception is enough because the handler only needs its type.
     * Assert HTTP 413 and the documented photo-size guidance supplied to the client.
     */
    @Test
    void uploadSizeLimitReturnsPayloadTooLarge() {
        assertError(handler.tooBig(mock(MaxUploadSizeExceededException.class)),
                HttpStatus.PAYLOAD_TOO_LARGE, "Photo 3 MB se chhoti honi chahiye");
    }

    /**
     * Covers a multipart request that omitted the required file part.
     *
     * <p>Provide the missing part name and verify it is included in the HTTP 400 message, helping
     * a caller understand which upload field was absent.
     */
    @Test
    void missingUploadPartReturnsBadRequest() {
        assertError(handler.noPart(new MissingServletRequestPartException("file")),
                HttpStatus.BAD_REQUEST, "Photo (file) nahi mili");
    }

    /**
     * Covers a parameter whose supplied value cannot be converted to the expected type.
     *
     * <p>The handler should classify this as caller input error (HTTP 400) rather than an
     * unexpected server failure, and should return its stable generic parameter message.
     */
    @Test
    void invalidRequestParameterReturnsBadRequest() {
        assertError(handler.badParam(mock(MethodArgumentTypeMismatchException.class)),
                HttpStatus.BAD_REQUEST, "Galat value bheji gayi");
    }

    /**
     * Covers requests made with an unsupported HTTP method.
     *
     * <p>Act: provide POST as the rejected method. Assert: the status is 405 and the response
     * explains that method in the user-facing message, including the guidance for using the
     * website rather than opening the link directly in a browser.
     */
    @Test
    void unsupportedMethodIncludesMethodInHelpfulMessage() {
        ResponseEntity<Map<String, String>> response =
                handler.wrongMethod(new HttpRequestMethodNotSupportedException("POST"));

        assertEquals(HttpStatus.METHOD_NOT_ALLOWED, response.getStatusCode());
        assertEquals("Ye link browser mein khol kar nahi chalta (POST allowed nahi). Website ke andar se use karein.",
                response.getBody().get("error"));
    }

    /**
     * Covers an unsupported request content type.
     *
     * <p>A framework exception mock isolates the mapping behavior; the expected result is HTTP
     * 415 with the stable message used when a client sends a body in the wrong format.
     */
    @Test
    void unsupportedContentTypeReturnsUnsupportedMediaType() {
        assertError(handler.wrongType(mock(HttpMediaTypeNotSupportedException.class)),
                HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Galat data type bheja gaya");
    }

    /**
     * Covers a missing static resource such as a page or uploaded file.
     *
     * <p>The handler should use HTTP 404 and a safe message instead of surfacing framework
     * resource-resolution details.
     */
    @Test
    void missingStaticResourceReturnsNotFound() {
        assertError(handler.noResource(mock(NoResourceFoundException.class)),
                HttpStatus.NOT_FOUND, "Ye page ya file nahi mili");
    }

    /**
     * Covers the catch-all mapping for an unexpected server-side exception.
     *
     * <p>The exception contains a deliberately sensitive-looking message. Assert that the
     * response is HTTP 500 and contains only the generic client-safe text, proving internal
     * details are not copied into the API response.
     */
    @Test
    void unexpectedExceptionReturnsGenericInternalServerError() {
        assertError(handler.other(new IllegalStateException("database password must not be exposed")),
                HttpStatus.INTERNAL_SERVER_ERROR, "Server mein gadbad hui, thodi der baad try karein");
    }

    /**
     * Shared assertion for the handler's standard response body containing one {@code error} field.
     *
     * <p>Keeping status and body checks together ensures each mapping test verifies the complete
     * externally visible contract rather than checking only one part of the response.
     */
    private static void assertError(ResponseEntity<Map<String, String>> response,
                                    HttpStatus status, String message) {
        assertEquals(status, response.getStatusCode());
        assertEquals(Map.of("error", message), response.getBody());
    }
}
