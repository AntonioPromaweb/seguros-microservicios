package com.seguros.eurekaserver;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@Disabled("Requiere Config Server, Eureka y MariaDB en ejecucion")
@SpringBootTest
class EurekaServerApplicationTests {

	@Test
	void contextLoads() {
	}

}
