package com.example.pdf_signer.signer;

import java.security.PrivateKey;
import java.security.Provider;

public interface TokenSigner {

    byte[] sign(byte[] data, PrivateKey privateKey, Provider provider) throws Exception;
}
