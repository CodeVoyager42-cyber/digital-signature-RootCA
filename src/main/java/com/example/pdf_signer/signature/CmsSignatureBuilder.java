package com.example.pdf_signer.signature;

import java.security.PrivateKey;
import java.security.Provider;
import java.security.cert.X509Certificate;

public interface CmsSignatureBuilder {

    byte[] build(byte[] data, PrivateKey privateKey, Provider provider, X509Certificate certificate) throws Exception;
}
