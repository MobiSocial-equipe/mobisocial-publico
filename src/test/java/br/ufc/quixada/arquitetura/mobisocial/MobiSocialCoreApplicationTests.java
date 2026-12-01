package br.ufc.quixada.arquitetura.mobisocial;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "mobisocial.jwt.secret=test-only-jwt-signing-key-with-at-least-32-bytes")
class MobiSocialCoreApplicationTests {

	@Test
	void contextLoads() {
	}

}
