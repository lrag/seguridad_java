package com.curso.filtro;

import java.io.IOException;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

//@WebFilter("/seguro/*")
public class FiltroAutenticacion implements Filter {

    public FiltroAutenticacion() {
    }

	public void destroy() {
	}

	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {

		System.out.println("Filtro seguridad");
		
		HttpServletRequest rq = (HttpServletRequest) request;
		HttpServletResponse rp = (HttpServletResponse) response;
		
		HttpSession sesion = rq.getSession(false); 
		if(sesion == null || sesion.getAttribute("usuario")==null){
			//Si pusieramos "@WebFilter("/*")" podriamos tener problemas de 
			//redireccinamiento, ya que si solicitamos cualquier registro
			//vamos a login, y login es cualquier registro
			rp.sendRedirect("../login.html");
			return;
		}
		
		//Si se ejecuta esta línea la petición sigue hacia delante
		chain.doFilter(request, response);
				
	}

	public void init(FilterConfig fConfig) throws ServletException {
	}

}
