package com.example.pdf_signer.signature;

import org.bouncycastle.cert.jcajce.JcaCertStore;
import org.bouncycastle.cms.*;
import org.bouncycastle.cms.jcajce.JcaSignerInfoGeneratorBuilder;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.bouncycastle.operator.ContentSigner;
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder;
import org.bouncycastle.operator.jcajce.JcaDigestCalculatorProviderBuilder;
import org.springframework.stereotype.Component;

import java.security.PrivateKey;
import java.security.Provider;
import java.security.Security;
import java.security.cert.X509Certificate;
import java.util.Collections;

@Component
public class BouncyCastleCmsSignatureBuilder implements CmsSignatureBuilder {

    static {
        Security.addProvider(new BouncyCastleProvider());
    }

    @Override
    public byte[] build(byte[] data, PrivateKey privateKey, Provider provider, X509Certificate certificate) throws Exception {
        ContentSigner contentSigner = new JcaContentSignerBuilder("SHA256withRSA")
                .setProvider(provider)
                .build(privateKey);

        CMSSignedDataGenerator gen = new CMSSignedDataGenerator();
        gen.addSignerInfoGenerator(new JcaSignerInfoGeneratorBuilder(
                new JcaDigestCalculatorProviderBuilder().setProvider("BC").build()
        ).build(contentSigner, certificate));
        gen.addCertificates(new JcaCertStore(Collections.singletonList(certificate)));

        return gen.generate(new CMSProcessableByteArray(data), false).getEncoded();
    }
}
