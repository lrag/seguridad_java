package com.curso;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.server.servlet.context.ServletComponentScan;

//@ServletComponentScan registra los servlets, filtros y oyentes anotados con @WebServlet, @WebFilter y @WebListener
//
//Los JSP están en src/main/webapp: se sirven al arrancar desde el IDE o con mvn spring-boot:run
//(un jar ejecutable con java -jar no soporta JSP)
@ServletComponentScan
@SpringBootApplication
public class Aplicacion {

	public static void main(String[] args) {
		SpringApplication.run(Aplicacion.class, args);
	}

}
