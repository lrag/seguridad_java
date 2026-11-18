package com.curso.oyente;

import java.util.EnumSet;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.SessionCookieConfig;
import jakarta.servlet.SessionTrackingMode;
import jakarta.servlet.annotation.WebListener;

//Este listener se recibirá un evento cuando se inicie el contexto de la aplicación en el servidor
//
//Aquí configuramos la sesión y su cookie. Es lo que antes estaba en el <session-config> del web.xml
//(se conserva en la raíz del proyecto para poder enseñarlo) y es equivalente a las propiedades
//server.servlet.session.* de Spring Boot, que no usamos para tenerlo todo en un sitio
@WebListener
public class OyenteContexto implements ServletContextListener {

    public OyenteContexto() {
    }

	@Override
	public void contextInitialized(ServletContextEvent sce) {

		//Por defecto tomcat utiliza httpOnly=true para el jsessionid
		//Esto quiere decir que no se puede leer la jsessionid desde
		//javascript
		//En un tomcat instalado se puede cambiar en su context.xml
		//<Context useHttpOnly="false">
		//(en Spring Boot sería server.servlet.session.cookie.http-only=false)

		System.out.println("====================================================");
		System.out.println("Contexto inicializado.");

		ServletContext ctx = sce.getServletContext();

		//Tiempo de inactividad tras el que caduca la sesión, en minutos (<session-timeout>30</session-timeout>)
		ctx.setSessionTimeout(30);

		//El id de sesión solo viaja en la cookie, nunca en la URL (<tracking-mode>COOKIE</tracking-mode>)
		ctx.setSessionTrackingModes(EnumSet.of(SessionTrackingMode.COOKIE));

		//La cookie solo se enviará a esta url pattern
		//getContextPath() para no depender del contexto en el que se despliegue ("" en Spring Boot)
		SessionCookieConfig scf = ctx.getSessionCookieConfig();
		System.out.println("PATH ANTES  :"+scf.getPath());
		scf.setPath(ctx.getContextPath() + "/seguro");
		System.out.println("PATH DESPUES:"+scf.getPath());

		//Más opciones:
		scf.setHttpOnly(true); //No podrá ser accedida desde JS
							   //diga lo que diga la conf del servidor

		//Esto add una exigencia extra, solo se enviara la
		//cookie al navegador si es sobre https
		//scf.setSecure(true);

		//Atributo SameSite de la cookie de sesión (Servlet 6). El resto de cookies lo reciben en SameSiteFilter
		scf.setAttribute("SameSite", "Lax");

		System.out.println("Is http only:"+scf.isHttpOnly());
		System.out.println("Is secure   :"+scf.isSecure());
		System.out.println("SameSite    :"+scf.getAttribute("SameSite"));
	}

	@Override
	public void contextDestroyed(ServletContextEvent arg0) {

	}

}
