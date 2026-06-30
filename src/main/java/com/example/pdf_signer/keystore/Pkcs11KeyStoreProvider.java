package com.example.pdf_signer.keystore;

import com.example.pdf_signer.config.Pkcs11Properties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.File;
import java.net.URL;
import java.security.KeyStore;
import java.security.Provider;
import java.security.Security;

@Component
public class Pkcs11KeyStoreProvider implements KeyStoreProvider {

    private static final Logger log = LoggerFactory.getLogger(Pkcs11KeyStoreProvider.class);

    private final KeyStore keyStore;
    private final Provider provider;
    private final String pin;

    public Pkcs11KeyStoreProvider(Pkcs11Properties properties) throws Exception {
        this.pin = properties.getPin();
        String resolvedPath = resolveConfigPath(properties.getConfigPath());
        log.info("PKCS#11 config: {}", resolvedPath);

        Provider prototype = Security.getProvider("SunPKCS11");
        this.provider = prototype.configure(resolvedPath);
        Security.addProvider(this.provider);

        this.keyStore = KeyStore.getInstance("PKCS11", this.provider);
        this.keyStore.load(null, pin.toCharArray());
        log.info("PKCS#11 initialized. Has keys: {}", keyStore.aliases().hasMoreElements());
    }

    @Override
    public KeyStore.PrivateKeyEntry getSigningEntry() throws Exception {
        String alias = keyStore.aliases().nextElement();
        return (KeyStore.PrivateKeyEntry) keyStore.getEntry(
                alias, new KeyStore.PasswordProtection(pin.toCharArray()));
    }

    @Override
    public Provider getProvider() {
        return provider;
    }

    private static String resolveConfigPath(String configPath) {
        if (!configPath.startsWith("classpath:")) {
            return configPath;
        }
        try {
            String resource = configPath.substring("classpath:".length());
            URL url = Pkcs11KeyStoreProvider.class.getClassLoader().getResource(resource);
            return new File(url.toURI()).getAbsolutePath();
        } catch (Exception e) {
            throw new RuntimeException("Failed to resolve PKCS#11 config path", e);
        }
    }
}
