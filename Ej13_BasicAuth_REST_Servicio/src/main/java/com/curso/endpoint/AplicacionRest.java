package com.curso.endpoint;

import org.glassfish.jersey.server.ResourceConfig;
import org.springframework.stereotype.Component;

import jakarta.ws.rs.ApplicationPath;

//En todo el proyecto solo habrá una clase de estas características
//
//Con Spring Boot la aplicación JAX-RS tiene que ser un bean de tipo ResourceConfig (que es una
//jakarta.ws.rs.core.Application de Jersey) y hay que registrar los recursos a mano
@Component
@ApplicationPath("servicios")
public class AplicacionRest extends ResourceConfig {

	public AplicacionRest() {
		register(PeliculasRest.class);
	}

}
