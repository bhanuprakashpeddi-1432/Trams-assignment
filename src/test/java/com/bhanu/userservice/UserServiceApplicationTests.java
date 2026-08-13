package com.bhanu.userservice;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
@Disabled("Requires local PostgreSQL running")
class UserServiceApplicationTests {

	@Test
	@Disabled("Requires local PostgreSQL running. Database layer is tested via Testcontainers in UserRepositoryTest.")
	void contextLoads() {
	}

}
