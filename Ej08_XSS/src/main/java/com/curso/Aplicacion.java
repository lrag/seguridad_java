package com.curso;

import java.io.File;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.boot.web.server.servlet.ConfigurableServletWebServerFactory;
import org.springframework.boot.web.server.servlet.context.ServletComponentScan;
import org.springframework.context.annotation.Bean;

//@ServletComponentScan registra los servlets (@WebServlet) y el filtro (@WebFilter)
//
//Los JSP están en WebContent: se sirven al arrancar desde el IDE o con mvn spring-boot:run
//(un jar ejecutable con java -jar no soporta JSP)
@ServletComponentScan
@SpringBootApplication
public class Aplicacion {

	public static void main(String[] args) {
		SpringApplication.run(Aplicacion.class, args);
	}

	//Spring Boot busca el contenido web en src/main/webapp. Aquí le decimos que está
	//en WebContent, como en los proyectos para Tomcat
	//(ruta relativa al directorio desde el que se arranca: la carpeta del proyecto)
	@Bean
	WebServerFactoryCustomizer<ConfigurableServletWebServerFactory> raizWeb() {
		return factory -> factory.setDocumentRoot(new File("WebContent"));
	}

}
