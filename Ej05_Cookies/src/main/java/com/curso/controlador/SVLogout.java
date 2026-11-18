package com.curso.controlador;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

//El logout tiene que estar bajo /seguro: la cookie de sesión tiene ese path (ver OyenteContexto)
//y el navegador no la envía a ninguna otra URL. En /SVLogin no recibiríamos la sesión y no
//podríamos invalidarla
@WebServlet("/seguro/SVLogout")
public class SVLogout extends HttpServlet {
	private static final long serialVersionUID = 1L;

	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

		//Invalidamos la sesión. Con false no se crea una nueva si no la hay
		HttpSession sesion = request.getSession(false);
		if (sesion != null) {
			sesion.invalidate();
		}

		//Para borrar una cookie se envía otra con el mismo nombre y path y maxAge=0
		Cookie galleta = new Cookie("galletilla", "");
		galleta.setPath(request.getContextPath() + "/seguro");
		galleta.setMaxAge(0);
		response.addCookie(galleta);

		response.sendRedirect("../login.html");
	}

}
