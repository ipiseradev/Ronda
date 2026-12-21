package app.ronda;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@Import(TestcontainersConfiguration.class)
@SpringBootTest(properties = "ronda.jwt.secret=secreto-de-test-con-al-menos-32-caracteres")
class RondaBackendApplicationTests {

	@Test
	void contextLoads() {
	}

}
