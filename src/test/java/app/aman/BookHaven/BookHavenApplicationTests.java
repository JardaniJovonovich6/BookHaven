package app.aman.BookHaven;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(locations = "file:./.env", properties = "demo-data.enabled=false")
class BookHavenApplicationTests {

	@Test
	void contextLoads() {
	}

}
