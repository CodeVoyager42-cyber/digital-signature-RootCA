package com.example.pdf_signer.signer;

import org.springframework.stereotype.Component;

import java.security.PrivateKey;
import java.security.Provider;
import java.security.Signature;

@Component
public class Pkcs11TokenSigner implements TokenSigner {

    @Override
    public byte[] sign(byte[] data, PrivateKey privateKey, Provider provider) throws Exception {
        Signature signature = Signature.getInstance("SHA256withRSA", provider);
        signature.initSign(privateKey);
        signature.update(data);
        return signature.sign();
    }
}
