package cl.duoc.pasteleria;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

// Arranca la aplicación completa con una base H2 en memoria (modo MySQL) y una clave JWT de prueba.
// Así se comprueba que la configuración por variables de entorno funciona sin MariaDB.
@SpringBootTest(properties = {
		"DB_URL=jdbc:h2:mem:pasteleria;MODE=MySQL;DB_CLOSE_DELAY=-1",
		"DB_USER=sa",
		"DB_PASSWORD=",
		"JPA_DDL_AUTO=create-drop",
		// Clave solo para pruebas (32 bytes en Base64); no sirve fuera de este test.
		"JWT_SECRET=cHJ1ZWJhLXNvbG8tcGFyYS1jb250ZXh0LWxvYWRzLTMy",
		"DEMO_ADMIN_PASSWORD=admin1",
		"DEMO_VENDEDOR_PASSWORD=venta1",
		"DEMO_CLIENTE_PASSWORD=cliente1"
})
class PasteleriaApplicationTests {

	@Test
	void contextLoads() {
	}

}
