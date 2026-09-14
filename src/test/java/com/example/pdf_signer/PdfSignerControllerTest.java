package com.example.pdf_signer;

import com.example.pdf_signer.service.PdfSigningService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class PdfSignerControllerTest {

    private static final byte[] FAKE_PDF = "%PDF-1.4\n1 0 obj\n<<>>\nendobj\n%%EOF".getBytes(StandardCharsets.US_ASCII);

    private PdfSigningService signingService;
    private PdfSignerController controller;

    @BeforeEach
    void setUp() {
        signingService = mock(PdfSigningService.class);
        controller = new PdfSignerController(signingService);
    }

    @Test
    void signReturnsSignedPdf() throws Exception {
        byte[] signed = "signed-pdf-content".getBytes(StandardCharsets.ISO_8859_1);
        when(signingService.signPdf(FAKE_PDF)).thenReturn(signed);

        MockMultipartFile file = new MockMultipartFile("file", "doc.pdf", "application/pdf", FAKE_PDF);
        ResponseEntity<?> response = controller.sign(file);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getHeaders().getContentType()).isEqualTo(MediaType.APPLICATION_PDF);
        assertThat(response.getHeaders().getContentDisposition().getFilename())
                .isEqualTo("signed_doc.pdf");
        assertThat((byte[]) response.getBody()).isEqualTo(signed);
        verify(signingService).signPdf(FAKE_PDF);
    }

    @Test
    void signRejectsEmptyFile() {
        MockMultipartFile file = new MockMultipartFile("file", "empty.pdf", "application/pdf", new byte[0]);
        ResponseEntity<?> response = controller.sign(file);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(bodyMessage(response)).contains("empty");
        verifyNoInteractions(signingService);
    }

    @Test
    void signRejectsNonPdf() {
        byte[] notPdf = "not a pdf at all".getBytes(StandardCharsets.US_ASCII);
        MockMultipartFile file = new MockMultipartFile("file", "bad.txt", "text/plain", notPdf);
        ResponseEntity<?> response = controller.sign(file);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(bodyMessage(response)).contains("%PDF");
        verifyNoInteractions(signingService);
    }

    @Test
    void signReturns500WhenSigningFails() throws Exception {
        when(signingService.signPdf(FAKE_PDF)).thenThrow(new IOException("token unavailable"));

        MockMultipartFile file = new MockMultipartFile("file", "doc.pdf", "application/pdf", FAKE_PDF);
        ResponseEntity<?> response = controller.sign(file);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(bodyMessage(response)).contains("token unavailable");
        assertThat(response.getHeaders().getContentType()).isEqualTo(MediaType.APPLICATION_JSON);
    }

    @Test
    void healthReturnsUp() {
        ResponseEntity<Map<String, String>> response = controller.health();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).containsEntry("status", "UP");
    }

    @SuppressWarnings("unchecked")
    private static String bodyMessage(ResponseEntity<?> response) {
        Map<String, String> body = (Map<String, String>) response.getBody();
        assertThat(body).isNotNull();
        return body.get("message");
    }
}