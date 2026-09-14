package com.example.pdf_signer;

import com.example.pdf_signer.service.PdfSigningService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
<<<<<<< HEAD
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

=======
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

>>>>>>> 301af74c374c0f73a1fb8cdd83d38026b99569dc
@RestController
public class PdfSignerController {

    private static final Logger log = LoggerFactory.getLogger(PdfSignerController.class);
<<<<<<< HEAD
    private static final byte[] PDF_MAGIC = {'%', 'P', 'D', 'F'};

=======
>>>>>>> 301af74c374c0f73a1fb8cdd83d38026b99569dc
    private final PdfSigningService signingService;

    public PdfSignerController(PdfSigningService signingService) {
        this.signingService = signingService;
    }

    @GetMapping("/")
    public ResponseEntity<String> home() {
        String html = "<!DOCTYPE html><html><head><title>PDF Signer</title></head><body>" +
            "<h1>PDF Digital Signature</h1>" +
            "<form action='/sign' method='post' enctype='multipart/form-data'>" +
            "<input type='file' name='file' accept='.pdf' required><br><br>" +
            "<button type='submit'>Sign PDF</button>" +
            "</form></body></html>";
        return ResponseEntity.ok().contentType(MediaType.TEXT_HTML).body(html);
    }

<<<<<<< HEAD
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> body = new LinkedHashMap<>();
        body.put("status", "UP");
        body.put("service", "pdf-signer");
        body.put("timestamp", Instant.now().toString());
        return ResponseEntity.ok(body);
    }

    @GetMapping("/certificate")
    public void certificate(HttpServletResponse response) throws Exception {
        byte[] der;
        try {
            der = signingService.getSigningCertificate().getEncoded();
        } catch (Exception e) {
            log.error("Failed to export signer certificate", e);
            throw new IllegalStateException("Failed to export signer certificate: " + e.getMessage(), e);
        }
        response.setStatus(HttpStatus.OK.value());
        response.setContentType(MediaType.APPLICATION_OCTET_STREAM_VALUE);
        response.setHeader(HttpHeaders.CONTENT_DISPOSITION,
                ContentDisposition.attachment().filename("pdf-signer-cert.cer").build().toString());
        response.setContentLength(der.length);
        response.getOutputStream().write(der);
    }

    @PostMapping("/sign")
    public ResponseEntity<?> sign(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            log.warn("Rejected empty file upload");
            return error(HttpStatus.BAD_REQUEST, "Uploaded file is empty");
        }

        byte[] content;
        try {
            content = file.getBytes();
        } catch (IOException e) {
            log.error("Failed to read uploaded file", e);
            return error(HttpStatus.BAD_REQUEST, "Failed to read uploaded file");
        }

        if (!isPdf(content)) {
            log.warn("Rejected non-PDF upload '{}' ({} bytes)", file.getOriginalFilename(), content.length);
            return error(HttpStatus.BAD_REQUEST, "Uploaded file is not a valid PDF (missing %PDF header)");
        }

        try {
            log.info("Signing file: {} ({} bytes)", file.getOriginalFilename(), content.length);
            byte[] signed = signingService.signPdf(content);
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDisposition(ContentDisposition.attachment()
                    .filename(sanitizeFilename(signedFilename(file.getOriginalFilename()))).build());
            return ResponseEntity.ok().headers(headers).body(signed);
        } catch (Exception e) {
            log.error("Signing failed for '{}': {}", file.getOriginalFilename(), e.getMessage(), e);
            return error(HttpStatus.INTERNAL_SERVER_ERROR, "Signing failed: " + e.getMessage());
        }
    }

    private static boolean isPdf(byte[] content) {
        if (content.length < PDF_MAGIC.length) {
            return false;
        }
        for (int i = 0; i < PDF_MAGIC.length; i++) {
            if (content[i] != PDF_MAGIC[i]) {
                return false;
            }
        }
        return true;
    }

    private static String signedFilename(String original) {
        return (original == null || original.isBlank()) ? "signed.pdf" : "signed_" + original;
    }

    private static String sanitizeFilename(String filename) {
        return filename.replaceAll("[\\\\/:*?\"<>|]", "_");
    }

    private static ResponseEntity<Map<String, String>> error(HttpStatus status, String message) {
        Map<String, String> body = new LinkedHashMap<>();
        body.put("timestamp", Instant.now().toString());
        body.put("status", String.valueOf(status.value()));
        body.put("error", status.getReasonPhrase());
        body.put("message", message);
        return ResponseEntity.status(status).contentType(MediaType.APPLICATION_JSON).body(body);
    }
}
=======
    @PostMapping("/sign")
    public ResponseEntity<?> sign(@RequestParam("file") MultipartFile file) {
        try {
            log.info("Signing file: {}", file.getOriginalFilename());
            byte[] signed = signingService.signPdf(file.getBytes());
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDisposition(ContentDisposition.attachment()
                    .filename("signed_" + file.getOriginalFilename()).build());
            return ResponseEntity.ok().headers(headers).body(signed);
        } catch (Exception e) {
            log.error("Error: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().body("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }
}
>>>>>>> 301af74c374c0f73a1fb8cdd83d38026b99569dc
