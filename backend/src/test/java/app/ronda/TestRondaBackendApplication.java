package app.ronda;

import org.springframework.boot.SpringApplication;

public class TestRondaBackendApplication {

	public static void main(String[] args) {
		SpringApplication.from(RondaBackendApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
