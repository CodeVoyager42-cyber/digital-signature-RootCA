package com.example.pdf_signer.service;

import java.security.cert.X509Certificate;

public interface PdfSigningService {

    byte[] signPdf(byte[] pdfBytes) throws Exception;

    X509Certificate getSigningCertificate() throws Exception;
}
