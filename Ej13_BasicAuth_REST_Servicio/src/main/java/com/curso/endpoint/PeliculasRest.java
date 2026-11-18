package com.curso.endpoint;

import java.util.ArrayList;
import java.util.List;

import com.curso.endpoint.dto.PeliculaDTO;
import com.curso.modelo.entidad.Pelicula;
import com.curso.modelo.negocio.ServicioPeliculas;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("peliculas")
public class PeliculasRest {
	
	/*
	GET    /peliculas
	GET    /peliculas/{id}
	POST   /peliculas
	PUT    /peliculas/{id}
	DELETE /peliculas/{id}
	*/

	private ServicioPeliculas gestorPeliculas = new ServicioPeliculas();
	
	@POST
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response insertar(PeliculaDTO peliculaDTO){
		Pelicula pelicula = peliculaDTO.asPelicula();
		gestorPeliculas.insertarPelicula(pelicula);
		return Response.status(201).entity(pelicula).build();
	}
	
	@PUT
	@Path("{id}")
	@Consumes(MediaType.APPLICATION_JSON)
	public Response modificar(PeliculaDTO pelicula){
		//gestorPeliculas.modificarPelicula(pelicula.asPelicula());
		return Response.status(200).build();
	}
	
	@DELETE
	@Path("{id}")
	public Response borrar(@PathParam("id") int id){
		//gestorPeliculas.borrarPelicula(id);
		return Response.status(200).build();
	}
	
	//http://localhost:8080/Ej10_REST_Servicio/servicios/peliculas/5
	@GET
	@Produces(MediaType.APPLICATION_JSON)
	@Path("{id}")
	public Response buscar(@PathParam("id") int id){
		Pelicula pelicula = gestorPeliculas.buscarPelicula(id);
		if(pelicula!=null) {
			return Response.status(200).entity(new PeliculaDTO(pelicula)).build();
		} 
		return Response.status(404).entity("Pel�cula no encontrada").build();
	}

	@GET
	@Produces(MediaType.APPLICATION_JSON)
	//@Path("peliculas")
	public List<PeliculaDTO> listarTodos(){

		System.out.println("=======================================");
		System.out.println("LISTANDO PELICULAS");
		List<Pelicula> peliculas = gestorPeliculas.listarPeliculas();
		List<PeliculaDTO> peliculasDTO = new ArrayList<>();
		for(Pelicula c: peliculas){
			peliculasDTO.add(new PeliculaDTO(c));			
		}
		//llamada a la lógica de negocio
		return peliculasDTO;	
	}
	
}







