package com.example.pdf_signer.keystore;

import java.security.KeyStore;
import java.security.Provider;
<<<<<<< HEAD
import java.security.cert.X509Certificate;
=======
>>>>>>> 301af74c374c0f73a1fb8cdd83d38026b99569dc

public interface KeyStoreProvider {

    KeyStore.PrivateKeyEntry getSigningEntry() throws Exception;

<<<<<<< HEAD
    X509Certificate getSigningCertificate() throws Exception;

=======
>>>>>>> 301af74c374c0f73a1fb8cdd83d38026b99569dc
    Provider getProvider();
}
