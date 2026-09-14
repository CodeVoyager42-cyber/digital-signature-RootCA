package com.example.pdf_signer.service;

<<<<<<< HEAD
import java.security.cert.X509Certificate;

public interface PdfSigningService {

    byte[] signPdf(byte[] pdfBytes) throws Exception;

    X509Certificate getSigningCertificate() throws Exception;
=======
public interface PdfSigningService {

    byte[] signPdf(byte[] pdfBytes) throws Exception;
>>>>>>> 301af74c374c0f73a1fb8cdd83d38026b99569dc
}
