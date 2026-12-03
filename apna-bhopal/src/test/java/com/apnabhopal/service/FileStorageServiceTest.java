package com.apnabhopal.service;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.apnabhopal.exception.ApiException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.http.HttpStatus;

/**
 * Unit tests for local image storage and upload validation.
 *
 * <p>JUnit's {@link TempDir} supplies a fresh temporary directory for each test, so files are
 * isolated from the developer's uploads and automatically cleaned up. The service is created
 * directly rather than injected, because this test focuses on its filesystem behavior.
 */
class FileStorageServiceTest {

    /** Per-test storage root; JUnit creates and removes this directory automatically. */
    @TempDir
    Path temporaryDirectory;

    /**
     * Covers the complete lifecycle of a valid JPEG upload.
     *
     * <p>Arrange: provide bytes beginning with the JPEG file signature and configure the service
     * to use the temporary directory. Act: save the multipart file. Assert: the returned URL has
     * the expected generated-name pattern, the bytes on disk match exactly, and deleting by that
     * URL removes the file. This verifies content persistence and the URL-to-path deletion flow.
     */
    @Test
    void savesRecognizedJpegBytesAndReturnsUploadsUrl() throws Exception {
        byte[] jpeg = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 1, 2, 3};
        FileStorageService storage = new FileStorageService(temporaryDirectory.toString());

        String url = storage.saveImage(new MockMultipartFile("photo", "photo.jpg", "image/jpeg", jpeg));

        assertTrue(url.matches("/uploads/[a-f0-9]{32}\\.jpg"));
        Path saved = temporaryDirectory.resolve(Path.of(url).getFileName());
        assertArrayEquals(jpeg, Files.readAllBytes(saved));

        storage.delete(url);
        assertFalse(Files.exists(saved));
    }

    /**
     * Covers rejection of a file whose claimed type does not match its contents.
     *
     * <p>The multipart object deliberately claims both a JPEG filename and MIME type while its
     * payload is plain text. The service should inspect the bytes (not trust client metadata) and
     * raise HTTP 400 for the unsupported signature.
     */
    @Test
    void rejectsBytesThatDoNotHaveAnAllowedImageSignature() throws Exception {
        FileStorageService storage = new FileStorageService(temporaryDirectory.toString());
        MockMultipartFile textFile = new MockMultipartFile("photo", "photo.jpg", "image/jpeg",
                "not really an image".getBytes(java.nio.charset.StandardCharsets.UTF_8));

        ApiException error = assertThrows(ApiException.class, () -> storage.saveImage(textFile));

        org.junit.jupiter.api.Assertions.assertEquals(HttpStatus.BAD_REQUEST, error.getStatus());
    }
}
