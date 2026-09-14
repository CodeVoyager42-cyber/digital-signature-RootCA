package com.example.pdf_signer.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "pkcs11")
public class Pkcs11Properties {

<<<<<<< HEAD
    public static final String DEFAULT_KEY_ALIAS = "signingkey";

=======
>>>>>>> 301af74c374c0f73a1fb8cdd83d38026b99569dc
    private String configPath = "classpath:pkcs11.cfg";

    private String pin;

<<<<<<< HEAD
    private String alias = DEFAULT_KEY_ALIAS;

    private String library;

    private String slot;

    private int keySize = 2048;

    private boolean generateIfMissing = true;

    private String certSubjectDn = "CN=PDF Signer, O=IsiCod";

    private int certValidityDays = 3650;

=======
>>>>>>> 301af74c374c0f73a1fb8cdd83d38026b99569dc
    public String getConfigPath() {
        return configPath;
    }

    public void setConfigPath(String configPath) {
        this.configPath = configPath;
    }

    public String getPin() {
        return pin;
    }

    public void setPin(String pin) {
        this.pin = pin;
    }
<<<<<<< HEAD

    public String getAlias() {
        return alias;
    }

    public void setAlias(String alias) {
        this.alias = alias;
    }

    public String getLibrary() {
        return library;
    }

    public void setLibrary(String library) {
        this.library = library;
    }

    public String getSlot() {
        return slot;
    }

    public void setSlot(String slot) {
        this.slot = slot;
    }

    public int getKeySize() {
        return keySize;
    }

    public void setKeySize(int keySize) {
        this.keySize = keySize;
    }

    public boolean isGenerateIfMissing() {
        return generateIfMissing;
    }

    public void setGenerateIfMissing(boolean generateIfMissing) {
        this.generateIfMissing = generateIfMissing;
    }

    public String getCertSubjectDn() {
        return certSubjectDn;
    }

    public void setCertSubjectDn(String certSubjectDn) {
        this.certSubjectDn = certSubjectDn;
    }

    public int getCertValidityDays() {
        return certValidityDays;
    }

    public void setCertValidityDays(int certValidityDays) {
        this.certValidityDays = certValidityDays;
    }
}
=======
}
>>>>>>> 301af74c374c0f73a1fb8cdd83d38026b99569dc
