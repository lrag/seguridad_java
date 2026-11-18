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
//El objetivo de este filtro ser�a sanear los parametros de entrada

@WebFilter("/servicios/*")
public class FiltroXSS implements Filter {

	public void init(FilterConfig filterConfig) throws ServletException {
	}

	public void destroy() {
	}

	public void doFilter(ServletRequest request, ServletResponse response,
			FilterChain chain) throws IOException, ServletException {
		
		System.out.println("FiltroXSS");
		HttpServletRequest rq = (HttpServletRequest) request;
		//Aqui tendriamos que cambiar los parametros de entrada de
		//que nos vienen en la request, el roblema es que los parametros
		//del request son inmutables
		//Por lo que vamos a crearnos un wrapper de la request y ahí
		//ser� donde alteremos los parametros, de hecho rq no tiene
		//setParameter por ejemplo
		XSSRequestWrapper xssRq = new XSSRequestWrapper(rq);
		//la clave luego esta en que en el doFilter, el objeto que pasamos
		//es el que acabamos de crear, por ello en todos los servlet
		//le llegará el objeto envoltorio o wrapper
		chain.doFilter(xssRq, response);
	}

}







