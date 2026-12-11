package cl.duoc.pasteleria;

import cl.duoc.pasteleria.repository.CategoriaRepository;
import cl.duoc.pasteleria.repository.ProductoRepository;
import cl.duoc.pasteleria.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;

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

	@Autowired UsuarioRepository usuarioRepository;
	@Autowired CategoriaRepository categoriaRepository;
	@Autowired ProductoRepository productoRepository;

	@Test
	void contextLoads() {
	}

	// Con la base vacía, al arrancar se crean las 3 cuentas demo y el catálogo de ejemplo.
	@Test
	void alArrancarConLaBaseVaciaCargaCuentasDemoYCatalogo() {
		assertEquals(3, usuarioRepository.count());
		assertEquals(8, categoriaRepository.count());
		assertEquals(16, productoRepository.count());
	}

}
