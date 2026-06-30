package com.example.pdf_signer.service;

public interface PdfSigningService {

    byte[] signPdf(byte[] pdfBytes) throws Exception;
}
