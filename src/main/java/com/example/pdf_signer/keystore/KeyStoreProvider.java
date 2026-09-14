package com.example.pdf_signer.keystore;

import java.security.KeyStore;
import java.security.Provider;
import java.security.cert.X509Certificate;

public interface KeyStoreProvider {

    KeyStore.PrivateKeyEntry getSigningEntry() throws Exception;

    X509Certificate getSigningCertificate() throws Exception;

    Provider getProvider();
}
