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

import com.curso.modelo.entidad.Usuario;

@WebFilter("/*")
public class FiltroLog implements Filter {

    public FiltroLog() {
    }

	public void destroy() {
	}

	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
		
		HttpServletRequest rq = (HttpServletRequest) request;
		HttpServletResponse rp = (HttpServletResponse) response;
		
		HttpSession sesion = rq.getSession(false);
		String log = "Filtro log. Petición recibida: "+rq.getMethod()+" "+rq.getRequestURI();
		if(sesion!=null && sesion.getAttribute("usuario")!=null) {
			log = log + ". Usuario: "+((Usuario) sesion.getAttribute("usuario")).getLogin();
		} else {
			log = log + ". Usuario no autenticado.";
		}
		
		System.out.println(log);

		chain.doFilter(request, response);
	}

	public void init(FilterConfig fConfig) throws ServletException {
	}

}
