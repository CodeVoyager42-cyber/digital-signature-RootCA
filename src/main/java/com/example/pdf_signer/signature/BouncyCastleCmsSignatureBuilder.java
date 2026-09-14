package com.example.pdf_signer.signature;

<<<<<<< HEAD
import com.example.pdf_signer.signer.TokenSigner;
import org.bouncycastle.asn1.pkcs.PKCSObjectIdentifiers;
import org.bouncycastle.asn1.x509.AlgorithmIdentifier;
import org.bouncycastle.cert.jcajce.JcaCertStore;
import org.bouncycastle.cms.CMSProcessableByteArray;
import org.bouncycastle.cms.CMSSignedData;
import org.bouncycastle.cms.CMSSignedDataGenerator;
import org.bouncycastle.cms.jcajce.JcaSignerInfoGeneratorBuilder;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.bouncycastle.operator.ContentSigner;
import org.bouncycastle.operator.jcajce.JcaDigestCalculatorProviderBuilder;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
=======
import org.bouncycastle.cert.jcajce.JcaCertStore;
import org.bouncycastle.cms.*;
import org.bouncycastle.cms.jcajce.JcaSignerInfoGeneratorBuilder;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.bouncycastle.operator.ContentSigner;
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder;
import org.bouncycastle.operator.jcajce.JcaDigestCalculatorProviderBuilder;
import org.springframework.stereotype.Component;

>>>>>>> 301af74c374c0f73a1fb8cdd83d38026b99569dc
import java.security.PrivateKey;
import java.security.Provider;
import java.security.Security;
import java.security.cert.X509Certificate;
import java.util.Collections;

@Component
public class BouncyCastleCmsSignatureBuilder implements CmsSignatureBuilder {

<<<<<<< HEAD
    private static final AlgorithmIdentifier SHA256_WITH_RSA =
            new AlgorithmIdentifier(PKCSObjectIdentifiers.sha256WithRSAEncryption);

=======
>>>>>>> 301af74c374c0f73a1fb8cdd83d38026b99569dc
    static {
        Security.addProvider(new BouncyCastleProvider());
    }

<<<<<<< HEAD
    private final TokenSigner tokenSigner;

    public BouncyCastleCmsSignatureBuilder(TokenSigner tokenSigner) {
        this.tokenSigner = tokenSigner;
    }

    @Override
    public byte[] build(byte[] data, PrivateKey privateKey, Provider provider, X509Certificate certificate) throws Exception {
        ContentSigner contentSigner = new TokenContentSigner(tokenSigner, privateKey, provider);

        CMSSignedDataGenerator generator = new CMSSignedDataGenerator();
        generator.addSignerInfoGenerator(new JcaSignerInfoGeneratorBuilder(
                new JcaDigestCalculatorProviderBuilder().setProvider("BC").build()
        ).build(contentSigner, certificate));
        generator.addCertificates(new JcaCertStore(Collections.singletonList(certificate)));

        CMSSignedData signedData = generator.generate(new CMSProcessableByteArray(data), false);
        return signedData.getEncoded();
    }

    private static class TokenContentSigner implements ContentSigner {

        private final TokenSigner tokenSigner;
        private final PrivateKey privateKey;
        private final Provider provider;
        private final ByteArrayOutputStream buffer = new ByteArrayOutputStream();

        TokenContentSigner(TokenSigner tokenSigner, PrivateKey privateKey, Provider provider) {
            this.tokenSigner = tokenSigner;
            this.privateKey = privateKey;
            this.provider = provider;
        }

        @Override
        public AlgorithmIdentifier getAlgorithmIdentifier() {
            return SHA256_WITH_RSA;
        }

        @Override
        public OutputStream getOutputStream() {
            return buffer;
        }

        @Override
        public byte[] getSignature() {
            try {
                return tokenSigner.sign(buffer.toByteArray(), privateKey, provider);
            } catch (Exception e) {
                throw new IllegalStateException("PKCS#11 signature operation failed", e);
            }
        }
    }
}
=======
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
>>>>>>> 301af74c374c0f73a1fb8cdd83d38026b99569dc
