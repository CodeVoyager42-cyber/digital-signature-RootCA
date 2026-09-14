package com.example.pdf_signer.signature;

import com.example.pdf_signer.signer.TokenSigner;
import org.bouncycastle.asn1.x500.X500Name;
import org.bouncycastle.cert.X509CertificateHolder;
import org.bouncycastle.cert.jcajce.JcaX509CertificateConverter;
import org.bouncycastle.cert.jcajce.JcaX509v3CertificateBuilder;
import org.bouncycastle.cms.CMSSignedData;
import org.bouncycastle.cms.SignerInformation;
import org.bouncycastle.cms.CMSProcessableByteArray;
import org.bouncycastle.cms.SignerInformationStore;
import org.bouncycastle.cms.SignerInformationVerifier;
import org.bouncycastle.cms.jcajce.JcaSimpleSignerInfoVerifierBuilder;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.Provider;
import java.security.Security;
import java.security.Signature;
import java.security.cert.X509Certificate;
import java.util.Collection;
import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;

class BouncyCastleCmsSignatureBuilderTest {

    private KeyPair keyPair;
    private X509Certificate certificate;

    @BeforeEach
    void setUp() throws Exception {
        if (Security.getProvider("BC") == null) {
            Security.addProvider(new BouncyCastleProvider());
        }

        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        keyPair = generator.generateKeyPair();

        certificate = buildSelfSignedCertificate(keyPair);
    }

    @Test
    void buildProducesVerifiableDetachedCmsSignature() throws Exception {
        byte[] data =
                "document content to be signed".getBytes(StandardCharsets.UTF_8);


        CountingTokenSigner tokenSigner = new CountingTokenSigner();

        BouncyCastleCmsSignatureBuilder builder =
                new BouncyCastleCmsSignatureBuilder(tokenSigner);

        byte[] cmsBytes = builder.build(
                data,
                keyPair.getPrivate(),
                new BouncyCastleProvider(),
                certificate
        );

        assertThat(tokenSigner.invocations).isEqualTo(1);

        CMSSignedData signedData =
                new CMSSignedData(
                        new CMSProcessableByteArray(data),
                        cmsBytes
                );

        SignerInformationStore store = signedData.getSignerInfos();
        Collection<SignerInformation> signers = store.getSigners();

        assertThat(signers).hasSize(1);

        SignerInformation signer = signers.iterator().next();

        SignerInformationVerifier verifier =
                new JcaSimpleSignerInfoVerifierBuilder()
                        .setProvider("BC")
                        .build(keyPair.getPublic());

        assertThat(signer.verify(verifier)).isTrue();

        assertThat(
                signedData
                        .getCertificates()
                        .getMatches(signer.getSID())
        ).hasSize(1);
    }

    @Test
    void buildProducesDetachedSignatureWithoutContent() throws Exception {
        byte[] data =
                "another document".getBytes(StandardCharsets.UTF_8);

        BouncyCastleCmsSignatureBuilder builder =
                new BouncyCastleCmsSignatureBuilder(
                        new CountingTokenSigner()
                );

        byte[] cmsBytes = builder.build(
                data,
                keyPair.getPrivate(),
                new BouncyCastleProvider(),
                certificate
        );

        CMSSignedData signedData =
                new CMSSignedData(cmsBytes);

        assertThat(signedData.getSignedContent()).isNull();
    }
    private static X509Certificate buildSelfSignedCertificate(
            KeyPair keyPair
    ) throws Exception {

        long now = System.currentTimeMillis();

        X500Name subject =
                new X500Name(
                        "CN=Test Signer, O=MyOrg, C=US"
                );

        JcaX509v3CertificateBuilder certBuilder =
                new JcaX509v3CertificateBuilder(
                        subject,
                        BigInteger.valueOf(now),
                        new Date(now - 86_400_000L),
                        new Date(now + 31_536_000_000L),
                        subject,
                        keyPair.getPublic()
                );

        X509CertificateHolder holder =
                certBuilder.build(
                        new JcaContentSignerBuilder("SHA256withRSA")
                                .setProvider("BC")
                                .build(keyPair.getPrivate())
                );

        return new JcaX509CertificateConverter()
                .setProvider("BC")
                .getCertificate(holder);
    }

    private static class CountingTokenSigner implements TokenSigner {

        private int invocations;

        @Override
        public byte[] sign(
                byte[] data,
                PrivateKey privateKey,
                Provider provider
        ) throws Exception {

            invocations++;

            Signature signature =
                    Signature.getInstance("SHA256withRSA");

            signature.initSign(privateKey);
            signature.update(data);

            return signature.sign();
        }
    }
}