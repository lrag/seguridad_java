package com.curso.controlador;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/seguro/SVClientes")
public class SVClientes extends HttpServlet {
	private static final long serialVersionUID = 1L;
       
    public SVClientes() {
        super();
    }
    
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		System.out.println("Petición recibida en SVClientes");
		
		/*
		HttpSession sesion = request.getSession(false);
		if(sesion==null || sesion.getAttribute("usuario")==null) {
			response.sendRedirect("../login.html");
			return;
		}
		*/		
		
		request.getRequestDispatcher("clientes.jsp").forward(request, response);
	}

	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		doGet(request, response);
		
		/*
		HttpSession sesion = request.getSession(false);
		if(sesion==null || sesion.getAttribute("usuario")==null) {
			response.sendRedirect("../login.html");
			return;
		}
		*/			
		
		//servicioClientes.insertar(cliente);
		
	}

}



