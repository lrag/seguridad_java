package com.curso;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.server.servlet.context.ServletComponentScan;

//@ServletComponentScan registra los servlets anotados con @WebServlet del paquete 'servlets'
//
//Los main _0N_Prueba_* no son parte de la aplicación: se lanzan aparte, con la aplicación arrancada
@ServletComponentScan(basePackages = "servlets")
@SpringBootApplication
public class Aplicacion {

	public static void main(String[] args) {
		SpringApplication.run(Aplicacion.class, args);
	}

}
