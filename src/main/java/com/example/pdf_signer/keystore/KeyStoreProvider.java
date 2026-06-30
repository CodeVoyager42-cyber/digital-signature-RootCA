package com.example.pdf_signer.keystore;

import java.security.KeyStore;
import java.security.Provider;

public interface KeyStoreProvider {

    KeyStore.PrivateKeyEntry getSigningEntry() throws Exception;

    Provider getProvider();
}
