package com.example.pdf_signer.service;

import com.example.pdf_signer.keystore.KeyStoreProvider;
import com.example.pdf_signer.signature.CmsSignatureBuilder;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.interactive.digitalsignature.PDSignature;
import org.apache.pdfbox.pdmodel.interactive.digitalsignature.SignatureInterface;
import org.apache.pdfbox.pdmodel.interactive.digitalsignature.SignatureOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.KeyStore;
import java.security.PrivateKey;
import java.security.Provider;
import java.security.cert.X509Certificate;
import java.util.Calendar;

@Service
public class PdfSigningServiceImpl implements PdfSigningService {

    private static final Logger log = LoggerFactory.getLogger(PdfSigningServiceImpl.class);

    private final KeyStoreProvider keyStoreProvider;
    private final CmsSignatureBuilder cmsSignatureBuilder;

    public PdfSigningServiceImpl(KeyStoreProvider keyStoreProvider,
                                 CmsSignatureBuilder cmsSignatureBuilder) {
        this.keyStoreProvider = keyStoreProvider;
        this.cmsSignatureBuilder = cmsSignatureBuilder;
    }

    @Override
    public byte[] signPdf(byte[] pdfBytes) throws Exception {
        KeyStore.PrivateKeyEntry entry = keyStoreProvider.getSigningEntry();
        PrivateKey privateKey = entry.getPrivateKey();
        X509Certificate cert = (X509Certificate) entry.getCertificate();
        Provider provider = keyStoreProvider.getProvider();

        try (PDDocument doc = Loader.loadPDF(pdfBytes)) {
            PDSignature signature = new PDSignature();
            signature.setFilter(PDSignature.FILTER_ADOBE_PPKLITE);
            signature.setSubFilter(PDSignature.SUBFILTER_ADBE_PKCS7_DETACHED);
            signature.setName("Digital Signer");
            signature.setReason("Document Signing");
            signature.setSignDate(Calendar.getInstance());

            SignatureOptions options = new SignatureOptions();

            doc.addSignature(signature,
                    new PdfBoxSigner(privateKey, provider, cmsSignatureBuilder, cert),
                    options);

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            doc.saveIncremental(out);
            return out.toByteArray();
        }
    }

<<<<<<< HEAD
    @Override
    public X509Certificate getSigningCertificate() throws Exception {
        return keyStoreProvider.getSigningCertificate();
    }

=======
>>>>>>> 301af74c374c0f73a1fb8cdd83d38026b99569dc
    private static class PdfBoxSigner implements SignatureInterface {

        private final PrivateKey privateKey;
        private final Provider provider;
        private final CmsSignatureBuilder cmsSignatureBuilder;
        private final X509Certificate certificate;

        PdfBoxSigner(PrivateKey privateKey, Provider provider,
                     CmsSignatureBuilder cmsSignatureBuilder,
                     X509Certificate certificate) {
            this.privateKey = privateKey;
            this.provider = provider;
            this.cmsSignatureBuilder = cmsSignatureBuilder;
            this.certificate = certificate;
        }

        @Override
        public byte[] sign(InputStream content) throws IOException {
            try {
                ByteArrayOutputStream buffer = new ByteArrayOutputStream();
                byte[] tmp = new byte[8192];
                int n;
                while ((n = content.read(tmp)) != -1) {
                    buffer.write(tmp, 0, n);
                }
                byte[] data = buffer.toByteArray();

                return cmsSignatureBuilder.build(data, privateKey, provider, certificate);
            } catch (Exception e) {
                throw new IOException("Sign failed: " + e.getMessage(), e);
            }
        }
    }
}
