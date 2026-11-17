package py.una.pol.biblioteca;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada del backend.
 * @SpringBootApplication activa la configuración automática de Spring Boot y el escaneo de
 * componentes: Spring busca en este paquete y sus subpaquetes las clases anotadas
 * (@RestController, @Service, @Repository, @Configuration...) y las crea/conecta solas.
 */
@SpringBootApplication
public class BibliotecaApplication {

	/** Arranca el servidor web embebido (Tomcat, puerto 8080 por defecto) y el contexto de Spring. */
	public static void main(String[] args) {
		SpringApplication.run(BibliotecaApplication.class, args);
	}

}
