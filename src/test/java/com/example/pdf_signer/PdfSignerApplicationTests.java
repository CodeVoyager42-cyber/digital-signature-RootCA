package com.example.pdf_signer;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
@Disabled("Requires a configured PKCS#11 token (e.g. SoftHSM2); functionality is covered by unit tests")
class PdfSignerApplicationTests {

	@Test
	void contextLoads() {
	}

}