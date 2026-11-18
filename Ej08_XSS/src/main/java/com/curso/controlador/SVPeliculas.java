package com.curso.controlador;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import com.curso.modelo.entidad.Pelicula;

//Este ejemplo muestra como se podria inyectar javascript en una bbdd simulada
//si no validamos los datos de entrada
@WebServlet("/SVPeliculas")
public class SVPeliculas extends HttpServlet {

	private static final long serialVersionUID = 1L;
    
    public SVPeliculas() {
        super();
    }
    
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

		String accion = request.getParameter("accion"); 

		
		String siguienteVista = "formularioPeliculas.jsp";
		if("verResumen".equals(accion)){			
			siguienteVista = "resumenPelicula.jsp";
		} 		
		
		request.getRequestDispatcher(siguienteVista).
			forward(request,response);		
	}
	
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
	
		Integer idPelicula = null;
		try {
			idPelicula = Integer.valueOf(request.getParameter("idPelicula"));
		} catch (NumberFormatException e) {
			//No hacemos nada: solo falla cuando estan modificando(no se implemento)
		}
		String titulo = request.getParameter("titulo");
		String director = request.getParameter("director");
		String genero = request.getParameter("genero");
		Integer year = Integer.valueOf(request.getParameter("year"));
		
		//Construir objetos del modelo con los parametros recibidos
		Pelicula p = new Pelicula(idPelicula, titulo, director, genero, year);
		
		//Validar los objetos
		//...
		
		//Averiguar que nos están pidiendo
		String accion = request.getParameter("accion");
		
		//Llamar al método de negocio adecuado
		if("insertar".equals(accion)){
			//gestorPeliculas.insertar(p);
			//Simulamos la inserccion en la bb.dd dejando la película en la HttpSession
			HttpSession sesion = request.getSession(true);
			sesion.setAttribute("peliculaSel", p);
		} else if("modificar".equals(accion)){
			//gestorPeliculas.modificar(p);
		} else if("borrar".equals(accion)){
			//gestorPeliculas.borrar(p);
		}
		
		response.sendRedirect("SVPeliculas?accion=verResumen");
	
	}

}
